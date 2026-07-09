package com.survey.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("t_question")
public class Question {

    @TableId(type = IdType.AUTO)
    private Long questionId;

    private Long surveyId;

    private Integer questionType;

    private String content;

    private String options;

    private Integer sortOrder;

    private Integer isRequired;

    private String jumpRules;
}
