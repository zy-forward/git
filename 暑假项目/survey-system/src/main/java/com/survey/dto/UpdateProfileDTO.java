package com.survey.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class UpdateProfileDTO {

    @NotBlank(message = "昵称不能为空")
    private String nickname;

    private String avatar;
}
