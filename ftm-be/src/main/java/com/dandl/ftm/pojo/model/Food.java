package com.dandl.ftm.pojo.model;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class Food {
    private Long foodId;
    private String foodName;
    private Integer foodFreshness;
    private String foodSource;
    private String foodIngredient;
    private String foodImageUrl;
    private String foodEncodeUrl;
    private Long fridgeFoodId;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    private Integer isDeleted;

}
