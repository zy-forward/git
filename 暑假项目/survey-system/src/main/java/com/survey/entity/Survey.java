package com.survey.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_survey")
public class Survey {

    @TableId(type = IdType.AUTO)
    private Long surveyId;

    private Long creatorId;

    private String title;

    private String description;

    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    private LocalDateTime deadline;

    private Integer isAnonymous;

    private String jumpLogic;

    @TableField(exist = false)
    private String creatorAccount;
}
