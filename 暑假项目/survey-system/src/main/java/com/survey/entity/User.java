package com.survey.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_user")
public class User {

    @TableId(type = IdType.AUTO)
    private Long userId;

    private String username;

    private String password;

    private String role;

    private String nickname;

    private String avatar;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
