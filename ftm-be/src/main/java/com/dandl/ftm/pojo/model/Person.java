package com.dandl.ftm.pojo.model;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Person {
    private Long personId;
    private String personName;
    private Integer personAge;
    private String personFoodCantEat;
    private Long fridgePersonId;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    private Integer isDeleted;
}
