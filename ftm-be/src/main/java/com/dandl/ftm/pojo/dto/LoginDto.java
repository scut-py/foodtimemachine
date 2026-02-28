package com.dandl.ftm.pojo.dto;

import lombok.Data;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Data
public class LoginDto {
    @Email
    @NotBlank
    private String fridgeEmail;
    @NotBlank
    private String password;
}
