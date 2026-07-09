package com.survey.service;

import com.survey.dto.QuestionBatchDTO;
import com.survey.entity.Question;

import java.util.List;

public interface QuestionService {

    /**
     * 批量保存题目（先删旧再插新，实现编辑覆盖）
     */
    void batchSaveQuestions(QuestionBatchDTO dto);

    /**
     * 根据问卷ID获取题目列表（按sort_order排序）
     */
    List<Question> getQuestionsBySurveyId(Long surveyId);

    /**
     * 删除单个题目
     */
    void deleteQuestion(Long questionId);
}
