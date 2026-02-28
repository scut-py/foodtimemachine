package com.dandl.ftm.pojo.dto;

import lombok.Data;

@Data
public class AddFoodDto {
    private String foodName;
    private Integer foodFreshness;
    private String foodSource;
    private String foodIngredient;
    private String foodImageUrl;
    private String foodEncodeUrl;
    private Long fridgeFoodId;
}
