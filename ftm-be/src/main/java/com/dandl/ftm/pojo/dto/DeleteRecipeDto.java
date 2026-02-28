package com.dandl.ftm.pojo.dto;

import lombok.Data;

@Data
public class DeleteRecipeDto {
    private String recipeName;
    private Long fridgeRecipeId;
}
