package com.survey.service;

import com.survey.vo.StatisticsVO;

import java.util.Map;

public interface StatisticsService {

    /**
     * 获取问卷统计结果
     */
    StatisticsVO getSurveyStatistics(Long surveyId);

    /**
     * 获取系统全局统计数据（管理后台用）
     */
    Map<String, Object> getSystemOverview();
}
