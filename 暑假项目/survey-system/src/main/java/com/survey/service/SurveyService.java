package com.survey.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.survey.dto.SurveyCreateDTO;
import com.survey.entity.Survey;

public interface SurveyService {

    /**
     * 创建问卷
     */
    Survey createSurvey(SurveyCreateDTO dto, Long creatorId);

    /**
     * 修改问卷
     */
    Survey updateSurvey(Long surveyId, SurveyCreateDTO dto);

    /**
     * 删除问卷（同时删除关联题目、答卷、答卷明细）
     */
    void deleteSurvey(Long surveyId);

    /**
     * 查询问卷详情
     */
    Survey getSurveyById(Long surveyId);

    /**
     * 根据creatorId分页查询我的问卷
     */
    IPage<Survey> listMySurveys(Long creatorId, int page, int size);

    /**
     * 管理员查看所有问卷
     */
    IPage<Survey> listAllSurveys(int page, int size);

    /**
     * 发布问卷
     */
    void publishSurvey(Long surveyId);

    /**
     * 关闭问卷
     */
    void closeSurvey(Long surveyId);
}
