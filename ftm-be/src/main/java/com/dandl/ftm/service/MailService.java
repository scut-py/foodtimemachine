package com.dandl.ftm.service;

public interface MailService {
    void sendVerificationCode(String toEmail, String code) ;
}
