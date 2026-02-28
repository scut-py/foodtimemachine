package com.dandl.ftm.pojo.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class FindFoodDto {

    private String foodName;
    private Long fridgeFoodId;
}
