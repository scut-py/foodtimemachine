package com.dandl.ftm.service.impl;

import com.dandl.ftm.exception.BusinessErrorEnum;
import com.dandl.ftm.exception.BusinessException;
import com.dandl.ftm.service.MailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class MailServiceImpl implements MailService {

    @Autowired
    private  JavaMailSender javaMailSender;
    @Value("${spring.mail.username}")
    private String from;

    @Override
    public void sendVerificationCode(String toEmail, String code) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(from);
            msg.setTo(toEmail);
            msg.setSubject("【FTM】邮箱验证码");
            msg.setText("您的验证码为：" + code + "，60秒内有效。如非本人操作请忽略。");
            javaMailSender.send(msg);
            log.info("发送验证码 {} 到 {}", code, toEmail);
        } catch (Exception e) {
            log.error("发送验证码失败"+e.getMessage());
            throw new BusinessException(BusinessErrorEnum.SEND_CODE_FAILED);
        }
    }
}
