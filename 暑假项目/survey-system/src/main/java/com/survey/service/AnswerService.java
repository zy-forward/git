package com.survey.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.survey.dto.AnswerSubmitDTO;
import com.survey.entity.Answer;

import java.util.Map;

public interface AnswerService {

    /**
     * 提交答卷（含防重复提交逻辑）
     */
    void submitAnswer(AnswerSubmitDTO dto, Long userId, String ip);

    /**
     * 根据问卷ID分页查询答卷列表
     */
    IPage<Answer> listAnswers(Long surveyId, int page, int size);

    /**
     * 查询答卷详情（主表+明细）
     */
    Map<String, Object> getAnswerDetail(Long answerId);
}
