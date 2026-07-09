package com.survey.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("t_answer_item")
public class AnswerItem {

    @TableId(type = IdType.AUTO)
    private Long itemId;

    private Long answerId;

    private Long questionId;

    private String answerContent;

    // 关联题目信息（非数据库字段）
    @TableField(exist = false)
    private String content;

    @TableField(exist = false)
    private Integer questionType;

    @TableField(exist = false)
    private String options;
}
