package com.survey.dto;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class QuestionBatchDTO {

    @NotNull(message = "问卷ID不能为空")
    private Long surveyId;

    @NotEmpty(message = "题目列表不能为空")
    @Valid
    private List<QuestionItemDTO> questions;
}
