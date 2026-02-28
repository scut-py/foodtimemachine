package com.dandl.ftm;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
@MapperScan("com.dandl.ftm.mapper")
@SpringBootApplication
public class FoodTimeMachineApplication {

    public static void main(String[] args) {
        SpringApplication.run(FoodTimeMachineApplication.class, args);
    }

}
