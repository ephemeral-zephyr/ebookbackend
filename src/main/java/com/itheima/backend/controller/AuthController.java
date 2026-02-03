package com.itheima.backend.controller;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.hutool.core.util.RandomUtil;
import com.itheima.backend.common.Result;
import com.itheima.backend.dto.UserResetPwdDTO;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.bind.annotation.*;
import com.itheima.backend.service.UserService;
import java.io.IOException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private UserService userService; // 👈 注入 UserService

    @Value("${spring.mail.username}")
    private String fromEmail;

    // 1. 登录用的：图形验证码
    @GetMapping("/login/captcha")
    public void getLoginCaptcha(HttpServletResponse response, HttpSession session) {
        try {
            // 1. 设置响应头
            response.setContentType("image/png");
            response.setHeader("Pragma", "No-cache");
            response.setHeader("Cache-Control", "no-cache");
            response.setDateHeader("Expires", 0);

            // 2. 生成验证码
            // 建议：暂时指定一个通用字体，防止系统字体加载失败
            LineCaptcha lineCaptcha = CaptchaUtil.createLineCaptcha(120, 40, 4, 20);

            // 3. 存入 Session
            session.setAttribute("LOGIN_CAPTCHA", lineCaptcha.getCode());
            System.out.println("验证码已生成: " + lineCaptcha.getCode()); // 在日志里看一眼有没有生成成功

            // 4. 写入流
            lineCaptcha.write(response.getOutputStream());

        } catch (Exception e) {
            // 💥 【关键】如果有错，这里一定会打印出来！
            System.err.println("验证码生成失败！！！");
            e.printStackTrace();
        }
    }

    // 2. 注册用的：发送邮箱验证码
    @PostMapping("/register/email-code")
    public Result<Void> sendRegisterCode(@RequestParam String email, HttpSession session) {
        // 👇 1. 先检查邮箱是否已注册
        if (userService.isEmailRegistered(email)) {
            return Result.error("该邮箱已注册，请直接登录");
        }
        // 生成 6 位随机数字
        String code = RandomUtil.randomNumbers(6);

        // 存入 Session，Key 叫 REGISTER_CODE (建议设置过期时间，这里简化处理)
        session.setAttribute("REGISTER_CODE", code);
        session.setAttribute("REGISTER_EMAIL", email); // 绑定邮箱，防止发给A验证给B

        // 2. 核心修改：存入当前时间戳 (用于计算有效期)
        session.setAttribute("REGISTER_TIME", System.currentTimeMillis());

        // 发送邮件
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(email);
            message.setSubject("【E-Book Reader】注册验证码");
            message.setText("您的注册验证码是：" + code + "，有效期5分钟。请勿泄露给他人。");
            mailSender.send(message);
            return Result.success();
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("邮件发送失败，请检查邮箱地址");
        }
    }

    // 1. 发送验证码接口
    // POST /api/auth/send-code?email=xxx@qq.com
    @PostMapping("/send-code")
    public Result<String> sendCode(@RequestParam String email) {
        userService.sendResetCode(email);
        return Result.success("验证码已发送，请注意查收");
    }

    // 2. 重置密码接口
    // POST /api/auth/reset-password
    @PostMapping("/reset-password")
    public Result<String> resetPassword(@RequestBody UserResetPwdDTO dto) {
        userService.resetPasswordByEmail(dto);
        return Result.success("密码重置成功，请重新登录");
    }
}