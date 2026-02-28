package com.dandl.ftm.pojo.model;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class Recipe {
    private Long recipeId;
    private String recipeName;
    private String recipeFoods;
    private String recipePersons;
    private String recipeSteps;
    private Long fridgeRecipeId;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    private Integer isDeleted;

}
