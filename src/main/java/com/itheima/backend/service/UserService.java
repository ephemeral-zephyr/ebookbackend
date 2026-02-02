package com.itheima.backend.service;

import com.itheima.backend.entity.User;
import com.itheima.backend.dto.UserInfoDTO;
import com.itheima.backend.repository.UserRepository;
import com.itheima.backend.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    // 1. 新增：对外提供检查邮箱的方法
    public boolean isEmailRegistered(String email) {
        return userRepository.existsByEmail(email);
    }

    // 注册
    public void register(String username, String password, String email, String avatar) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("用户名已存在");
        }
        // 👇 新增校验逻辑
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("该邮箱已被注册");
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

    // 👇 【新增】根据 ID 获取用户详情 (返回 DTO)
    public UserInfoDTO getUserInfo(Long userId) {
        // 1. 根据 ID 查询用户
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 2. 转换成 DTO (避免把密码返回给前端)
        UserInfoDTO dto = new UserInfoDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setAvatar(user.getAvatar());

        return dto;
    }

    // 👇 【新增】更新用户头像
    public void updateAvatar(Long userId, String avatarUrl) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        user.setAvatar(avatarUrl);
        userRepository.save(user); // JPA 的 save 方法会自动执行 update
    }

}

