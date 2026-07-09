package com.survey.vo;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class QuestionStat {

    private Long questionId;

    private String content;

    private Integer questionType;

    /** 选项统计（单选/多选题使用），key=选项内容，value=计数 */
    private Map<String, Integer> optionStats;

    /** 填空题回答列表 */
    private List<String> fillAnswers;

    /** 评分题平均分 */
    private Double avgScore;

    /** 评分题分数段分布，key=分数段(如"1-2")，value=计数 */
    private Map<String, Integer> scoreDistribution;
}
