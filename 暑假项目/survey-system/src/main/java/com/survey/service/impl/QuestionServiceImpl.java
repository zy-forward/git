package com.survey.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.survey.dto.QuestionBatchDTO;
import com.survey.dto.QuestionItemDTO;
import com.survey.entity.Question;
import com.survey.mapper.QuestionMapper;
import com.survey.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class QuestionServiceImpl implements QuestionService {

    @Autowired
    private QuestionMapper questionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchSaveQuestions(QuestionBatchDTO dto) {
        Long surveyId = dto.getSurveyId();

        // 先删除该问卷所有旧题目（实现编辑覆盖保存逻辑）
        QueryWrapper<Question> deleteWrapper = new QueryWrapper<>();
        deleteWrapper.eq("survey_id", surveyId);
        questionMapper.delete(deleteWrapper);

        // 再批量插入新题目
        for (QuestionItemDTO itemDTO : dto.getQuestions()) {
            Question question = new Question();
            question.setSurveyId(surveyId);
            question.setQuestionType(itemDTO.getQuestionType());
            question.setContent(itemDTO.getContent());
            // options字段是JSON字符串直接存储
            question.setOptions(itemDTO.getOptions());
            question.setSortOrder(itemDTO.getSortOrder());
            question.setIsRequired(itemDTO.getIsRequired());
            question.setJumpRules(itemDTO.getJumpRules());

            questionMapper.insert(question);
        }
    }

    @Override
    public List<Question> getQuestionsBySurveyId(Long surveyId) {
        // 按sort_order排序返回
        return questionMapper.selectBySurveyId(surveyId);
    }

    @Override
    public void deleteQuestion(Long questionId) {
        questionMapper.deleteById(questionId);
    }
}
