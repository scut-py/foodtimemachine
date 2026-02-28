package com.dandl.ftm.pojo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ForgetPwdDto {
    @Email
    @NotBlank
    private String fridgeEmail;
    @NotBlank
    private String fridgeNewPassword;
    @NotBlank
    private String verificationCode;
}
