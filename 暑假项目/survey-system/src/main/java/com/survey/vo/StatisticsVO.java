package com.survey.vo;

import lombok.Data;

import java.util.Arrays;
import java.util.List;

@Data
public class StatisticsVO {

    private Long surveyId;

    private String title;

    private Integer totalAnswers;

    private List<QuestionStat> questionStats;

    /**
     * 统计导出用的内部数据项
     */
    @Data
    public static class QuestionStatItem {
        private String questionContent;
        private String questionType;
        private String optionLabel;
        private String countOrValue;

        public QuestionStatItem(String questionContent, String questionType, String optionLabel, String countOrValue) {
            this.questionContent = questionContent;
            this.questionType = questionType;
            this.optionLabel = optionLabel;
            this.countOrValue = countOrValue;
        }

        public List<String> toList() {
            return Arrays.asList(questionContent, questionType, optionLabel, countOrValue);
        }
    }
}
