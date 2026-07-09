package com.survey.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class QuestionItemDTO {

    private Long questionId;

    @NotNull(message = "题目类型不能为空")
    private Integer questionType;

    private String content;

    private String options;

    private Integer sortOrder;

    private Integer isRequired;

    private String jumpRules;
}
