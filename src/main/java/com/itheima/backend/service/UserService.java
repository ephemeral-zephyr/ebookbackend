package com.itheima.backend.service;

import com.itheima.backend.entity.User;
import com.itheima.backend.repository.UserRepository;
import com.itheima.backend.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    // 注册
    public void register(String username, String password, String email, String avatar) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("用户名已存在");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(password); // ⚠️注意：生产环境请使用 BCrypt.hashpw 加密
        user.setEmail(email);   // 👈 保存邮箱
        user.setAvatar(avatar); // 👈 保存头像路径
        userRepository.save(user);
    }

    // 登录 (返回 Token)
    public String login(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("密码错误");
        }

        // 生成 Token
        return JwtUtils.generateToken(user.getId(), user.getUsername());
    }

    // 【新增】如果还没有这个方法，请加上
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
    }
}