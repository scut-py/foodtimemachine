package com.dandl.ftm.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BusinessErrorEnum {
    // 图片不能为空
    IMAGE_CANNOT_BE_EMPTY(1001, "图片不能为空"),
    // 图片格式错误
    IMAGE_FORMAT_ERROR(1002, "图片格式错误"),
    // 图片大小超出限制
    IMAGE_SIZE_EXCEEDED(1003, "图片大小超出限制"),
    // 图片上传失败
    IMAGE_UPLOAD_FAILED(1004, "图片上传失败"),



    TOKEN_INVALID_OR_EXPIRED(401, "Token无效或已过期"),
    //无法从Token中获取fridgeId
    FRIDGE_ID_NOT_FOUND(401, "无法从Token中获取fridgeId"),

    SEND_CODE_FAILED(1009, "发送验证码失败"),

    FRIDGE_EMAIL_EXIST(11111111, "邮箱已被注册llladfsdf"),

    PASSWORD_ERROR(1006, "密码错误"),

    VERIFICATION_CODE_ERROR(1005, "验证码错误或已过期"),

    FRIDGE_NOT_EXIST(1004, "用户不存在");



    private final int code;
    private final String message;

}