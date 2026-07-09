package com.survey.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.survey.common.Constants;
import com.survey.dto.SurveyCreateDTO;
import com.survey.entity.Answer;
import com.survey.entity.AnswerItem;
import com.survey.entity.Question;
import com.survey.entity.Survey;
import com.survey.mapper.AnswerItemMapper;
import com.survey.mapper.AnswerMapper;
import com.survey.mapper.QuestionMapper;
import com.survey.mapper.SurveyMapper;
import com.survey.service.SurveyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SurveyServiceImpl implements SurveyService {

    @Autowired
    private SurveyMapper surveyMapper;

    @Autowired
    private QuestionMapper questionMapper;

    @Autowired
    private AnswerMapper answerMapper;

    @Autowired
    private AnswerItemMapper answerItemMapper;

    @Override
    public Survey createSurvey(SurveyCreateDTO dto, Long creatorId) {
        Survey survey = new Survey();
        survey.setCreatorId(creatorId);
        survey.setTitle(dto.getTitle());
        survey.setDescription(dto.getDescription());
        // 状态默认草稿0
        survey.setStatus(Constants.SURVEY_STATUS_DRAFT);
        survey.setDeadline(dto.getDeadline());
        survey.setIsAnonymous(dto.getIsAnonymous() != null ? dto.getIsAnonymous() : 0);

        surveyMapper.insert(survey);
        return survey;
    }

    @Override
    public Survey updateSurvey(Long surveyId, SurveyCreateDTO dto) {
        Survey survey = surveyMapper.selectById(surveyId);
        if (survey == null) {
            throw new RuntimeException("问卷不存在");
        }
        // 只允许草稿状态的问卷编辑
        if (!survey.getStatus().equals(Constants.SURVEY_STATUS_DRAFT)) {
            throw new RuntimeException("只有草稿状态的问卷才能编辑");
        }

        survey.setTitle(dto.getTitle());
        survey.setDescription(dto.getDescription());
        survey.setDeadline(dto.getDeadline());
        survey.setIsAnonymous(dto.getIsAnonymous());

        surveyMapper.updateById(survey);
        return survey;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSurvey(Long surveyId) {
        Survey survey = surveyMapper.selectById(surveyId);
        if (survey == null) {
            throw new RuntimeException("问卷不存在");
        }

        // 1. 查询该问卷所有答卷
        QueryWrapper<Answer> answerQuery = new QueryWrapper<>();
        answerQuery.eq("survey_id", surveyId);
        List<Answer> answers = answerMapper.selectList(answerQuery);

        // 2. 删除所有答卷明细
        for (Answer answer : answers) {
            QueryWrapper<AnswerItem> itemQuery = new QueryWrapper<>();
            itemQuery.eq("answer_id", answer.getAnswerId());
            answerItemMapper.delete(itemQuery);
        }

        // 3. 删除所有答卷
        answerMapper.delete(answerQuery);

        // 4. 删除关联题目
        QueryWrapper<Question> questionQuery = new QueryWrapper<>();
        questionQuery.eq("survey_id", surveyId);
        questionMapper.delete(questionQuery);

        // 5. 删除问卷本身
        surveyMapper.deleteById(surveyId);
    }

    @Override
    public Survey getSurveyById(Long surveyId) {
        Survey survey = surveyMapper.selectById(surveyId);
        if (survey == null) {
            throw new RuntimeException("问卷不存在");
        }
        return survey;
    }

    @Override
    public IPage<Survey> listMySurveys(Long creatorId, int page, int size) {
        Page<Survey> pageParam = new Page<>(page, size);
        return surveyMapper.selectByCreatorId(pageParam, creatorId);
    }

    @Override
    public IPage<Survey> listAllSurveys(int page, int size) {
        Page<Survey> pageParam = new Page<>(page, size);
        return surveyMapper.selectAllWithCreator(pageParam);
    }

    @Override
    public void publishSurvey(Long surveyId) {
        Survey survey = surveyMapper.selectById(surveyId);
        if (survey == null) {
            throw new RuntimeException("问卷不存在");
        }
        if (survey.getStatus().equals(Constants.SURVEY_STATUS_PUBLISHED)) {
            throw new RuntimeException("该问卷已是发布状态");
        }
        if (survey.getStatus().equals(Constants.SURVEY_STATUS_CLOSED)) {
            throw new RuntimeException("已关闭的问卷不能重新发布，请重新创建");
        }
        survey.setStatus(Constants.SURVEY_STATUS_PUBLISHED);
        surveyMapper.updateById(survey);
    }

    @Override
    public void closeSurvey(Long surveyId) {
        Survey survey = surveyMapper.selectById(surveyId);
        if (survey == null) {
            throw new RuntimeException("问卷不存在");
        }
        if (survey.getStatus().equals(Constants.SURVEY_STATUS_DRAFT)) {
            throw new RuntimeException("草稿状态的问卷无需关闭");
        }
        if (survey.getStatus().equals(Constants.SURVEY_STATUS_CLOSED)) {
            throw new RuntimeException("该问卷已是关闭状态");
        }
        survey.setStatus(Constants.SURVEY_STATUS_CLOSED);
        surveyMapper.updateById(survey);
    }
}
