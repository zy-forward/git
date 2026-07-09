package com.survey.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class AnswerItemDTO {

    @NotNull(message = "题目ID不能为空")
    private Long questionId;

    private String answerContent;
}
