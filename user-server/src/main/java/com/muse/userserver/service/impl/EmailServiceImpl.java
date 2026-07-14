package com.muse.userserver.service.impl;

import com.muse.userserver.service.EmailService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class EmailServiceImpl implements EmailService {

    @Resource
    private JavaMailSender mailSender;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Value("${spring.mail.username}")
    private String fromEmail;

    private static final long CODE_TTL = 5;

    @Override
    public void sendVerificationCode(String email, String code, String purpose) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(email);
        message.setSubject("Muse 音乐平台 - " + purpose);
        message.setText("您的验证码是：" + code + "\n该验证码 5 分钟内有效，请勿泄露给他人。\n如非本人操作，请忽略此邮件。");
        mailSender.send(message);
    }

    @Override
    public void saveCode(String email, String code, String prefix) {
        redisTemplate.opsForValue().set(prefix + ":" + email, code, CODE_TTL, TimeUnit.MINUTES);
    }

    @Override
    public String getCode(String email, String prefix) {
        Object val = redisTemplate.opsForValue().get(prefix + ":" + email);
        return val == null ? null : val.toString();
    }

    @Override
    public void deleteCode(String email, String prefix) {
        redisTemplate.delete(prefix + ":" + email);
    }
}
