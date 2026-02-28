package com.dandl.ftm.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ParseJsonFoodDto {
        private String foodName;
        private int freshness;
        private String source;
        private String ingredient;
}
