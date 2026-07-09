package com.survey.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_answer")
public class Answer {

    @TableId(type = IdType.AUTO)
    private Long answerId;

    private Long surveyId;

    private Long userId;

    private String fillIp;

    private LocalDateTime submitTime;
}
