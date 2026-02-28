package com.dandl.ftm.exception;

import lombok.Data;

@Data
public class BusinessException extends RuntimeException {
    private final int code;
    public BusinessException(BusinessErrorEnum errorEnum) {
        super(errorEnum.getMessage());
        this.code = errorEnum.getCode();
    }
}