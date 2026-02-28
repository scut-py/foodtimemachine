package com.dandl.ftm.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChangeNameDto {
    @NotBlank
    private String fridgeName;
}
