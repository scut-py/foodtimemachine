package com.dandl.ftm.pojo.dto;

import lombok.Data;

@Data
public class UpdateFoodDto {
    private String foodName;
    private Integer foodFreshness;
    private String foodSource;
    private String foodIngredient;
    private Long fridgeFoodId;
}
