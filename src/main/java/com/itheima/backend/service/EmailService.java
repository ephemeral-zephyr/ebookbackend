package com.itheima.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired(required = false) // 允许为空，方便没有配置邮箱时也能启动
    private JavaMailSender mailSender;

    @Value("${spring.mail.username:fake@test.com}")
    private String fromEmail;

    public void sendCode(String toEmail, String code) {
        // 如果没有配置 mailSender，直接打印在控制台（调试模式）
        if (mailSender == null) {
            System.err.println("【模拟邮件发送】==========");
            System.err.println("收件人: " + toEmail);
            System.err.println("验证码: " + code);
            System.err.println("========================");
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("【EbookReader】找回密码验证码");
            message.setText("您的验证码是：" + code + "，有效期5分钟。如非本人操作请忽略。");
            mailSender.send(message);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("邮件发送失败");
        }
    }
}