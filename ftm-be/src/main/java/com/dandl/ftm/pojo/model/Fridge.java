package com.dandl.ftm.pojo.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Fridge {
    private Long fridgeId;
    private String fridgeName;
    private String fridgePassword;
    private String fridgeEmail;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    private Integer isDeleted;
}
