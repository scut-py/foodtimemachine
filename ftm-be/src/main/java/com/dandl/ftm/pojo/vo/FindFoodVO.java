package com.dandl.ftm.pojo.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FindFoodVO {
    private String foodName;
    private Integer foodFreshness;
    private String foodSource;
    private String foodIngredient;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;

}
