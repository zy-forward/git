package com.survey.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.survey.dto.AnswerItemDTO;
import com.survey.dto.AnswerSubmitDTO;
import com.survey.entity.Answer;
import com.survey.entity.AnswerItem;
import com.survey.entity.Question;
import com.survey.mapper.AnswerItemMapper;
import com.survey.mapper.AnswerMapper;
import com.survey.mapper.QuestionMapper;
import com.survey.service.AnswerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AnswerServiceImpl implements AnswerService {

    @Autowired
    private AnswerMapper answerMapper;

    @Autowired
    private AnswerItemMapper answerItemMapper;

    @Autowired
    private QuestionMapper questionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitAnswer(AnswerSubmitDTO dto, Long userId, String ip) {
        Long surveyId = dto.getSurveyId();

        // ===== 防重复提交核心逻辑 =====
        if (userId != null) {
            // 登录用户（含游客，游客userId为负数）：按userId+surveyId查是否已提交
            Answer existAnswer = answerMapper.selectByUserIdAndSurveyId(userId, surveyId);
            if (existAnswer != null) {
                throw new RuntimeException("您已填写过该问卷");
            }
        } else {
            // 匿名用户：按fillIp+surveyId查是否已提交
            Answer existAnswer = answerMapper.selectByIpAndSurveyId(ip, surveyId);
            if (existAnswer != null) {
                throw new RuntimeException("您已填写过该问卷");
            }
        }

        // 未提交则：先插入t_answer答卷主表
        Answer answer = new Answer();
        answer.setSurveyId(surveyId);
        // 游客userId为负数，存入userId字段标记游客身份
        answer.setUserId(userId);
        answer.setFillIp(ip);
        answer.setSubmitTime(LocalDateTime.now());
        answerMapper.insert(answer);

        // 获取插入后生成的answerId
        Long answerId = answer.getAnswerId();

        // 遍历items批量插入t_answer_item明细表
        for (AnswerItemDTO itemDTO : dto.getItems()) {
            AnswerItem item = new AnswerItem();
            item.setAnswerId(answerId);
            item.setQuestionId(itemDTO.getQuestionId());
            item.setAnswerContent(itemDTO.getAnswerContent());
            answerItemMapper.insert(item);
        }
    }

    @Override
    public IPage<Answer> listAnswers(Long surveyId, int page, int size) {
        Page<Answer> pageParam = new Page<>(page, size);
        return answerMapper.selectBySurveyId(pageParam, surveyId);
    }

    @Override
    public Map<String, Object> getAnswerDetail(Long answerId) {
        // 查询答卷主表
        Answer answer = answerMapper.selectById(answerId);
        if (answer == null) {
            throw new RuntimeException("答卷不存在");
        }

        // 查询答卷明细
        List<AnswerItem> items = answerItemMapper.selectByAnswerId(answerId);

        // 关联查询题目信息
        for (AnswerItem item : items) {
            Question question = questionMapper.selectById(item.getQuestionId());
            if (question != null) {
                item.setContent(question.getContent());
                item.setQuestionType(question.getQuestionType());
                item.setOptions(question.getOptions());
            }
        }

        // 返回主表+明细
        Map<String, Object> result = new HashMap<>();
        result.put("answer", answer);
        result.put("items", items);
        return result;
    }
}
