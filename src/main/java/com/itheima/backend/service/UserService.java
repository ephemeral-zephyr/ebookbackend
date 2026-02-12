package com.itheima.backend.service;

import com.itheima.backend.entity.User;
import com.itheima.backend.dto.UserInfoDTO;
import com.itheima.backend.utils.FileUtil;
import com.itheima.backend.entity.UserBook;
import java.util.List;

import com.itheima.backend.repository.UserRepository;
import com.itheima.backend.dto.UserResetPwdDTO; // 记得导入
import com.itheima.backend.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder; // 👇 1. 注入加密器

    @Autowired
    private EmailService emailService; // 注入刚才写的邮件服务

    // 用于临时存储验证码: Key=邮箱, Value=验证码
    // 注意：生产环境建议用 Redis，这里用 Map 演示
    private static final Map<String, String> codeMap = new ConcurrentHashMap<>();

    // 1. 发送验证码逻辑
    public void sendResetCode(String email) {
        // 检查邮箱是否存在
        if (!userRepository.existsByEmail(email)) {
            throw new RuntimeException("该邮箱未注册");
        }

        // 生成 6 位随机数
        String code = String.valueOf(new Random().nextInt(899999) + 100000);

        // 存入 Map (实际项目应该存 Redis 并设置过期时间)
        codeMap.put(email, code);

        // 发送邮件
        emailService.sendCode(email, code);
    }

    // 1. 新增：对外提供检查邮箱的方法
    public boolean isEmailRegistered(String email) {
        return userRepository.existsByEmail(email);
    }

    // 注册
    public void register(String username, String password, String email, String avatar) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("用户名已存在");
        }
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("该邮箱已被注册");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setAvatar(avatar);

        // 🔴 错误代码 (你原来是这样写的):
        // String encodedPwd = passwordEncoder.encode(user.getPassword()); // user是刚new出来的，getPassword()当然是null

        // 🟢 正确代码 (应该用传入的参数 password):
        String encodedPwd = passwordEncoder.encode(password);

        user.setPassword(encodedPwd);

        userRepository.save(user);
    }

    // 登录 (返回 Token)
    public String login(String account, String password) {
        // 👇 【修改核心】传入两次 account，分别匹配 username 和 email
        User user = userRepository.findByUsernameOrEmail(account, account)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("密码错误");
        }

        // 生成 Token
        return JwtUtils.generateToken(user.getId(), user.getUsername());
    }

    // 【新增】如果还没有这个方法，请加上
    public User findByUsername(String account) {
        // 👇 修改这里：也改成 findByUsernameOrEmail
        // 这样 Controller 传邮箱进来时，这里也能查到用户，就不会报“用户不存在”了
        return userRepository.findByUsernameOrEmail(account, account)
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
        // 👇 【核心修改】默认头像逻辑
        if (user.getAvatar() != null && !user.getAvatar().isEmpty()) {
            // 如果用户传了头像，就用用户的
            dto.setAvatar(user.getAvatar());
        } else {
            // 如果没传，用 DiceBear API 生成一个炫酷的头像 (基于用户名随机)
            // 风格1 (首字母): initials
            // 风格2 (极简像素): pixel-art
            // 风格3 ( Notion风): notionists
            String defaultAvatar = "https://api.dicebear.com/7.x/notionists/svg?seed=" + user.getUsername();
            dto.setAvatar(defaultAvatar);
        }

        return dto;
    }

    // 👇 【修改】更新用户头像 (带删除旧文件逻辑)
    public void updateAvatar(Long userId, String newAvatarUrl) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // ✅ 新增：如果用户原来有头像，且不是默认头像（FileUtil会判断），先删掉旧的
        if (user.getAvatar() != null && !user.getAvatar().isEmpty()) {
            // 如果新头像和旧头像一样（极其罕见的情况），就不删
            if (!user.getAvatar().equals(newAvatarUrl)) {
                // 调用工具类删除物理文件
                FileUtil.deleteFile(user.getAvatar());
            }
        }

        user.setAvatar(newAvatarUrl);
        userRepository.save(user);
    }

    // 👇 【新增】更新用户信息
    public void updateUserInfo(Long userId, String newUsername, String newEmail) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 如果传了 username，就更新
        if (newUsername != null && !newUsername.isBlank()) {
            // 逻辑：如果 新用户名 不等于 旧用户名 (说明用户想改名)
            if (!newUsername.equals(user.getUsername())) {
                // 再检查这个新名字是不是已经被别人注册了
                if (userRepository.findByUsername(newUsername).isPresent()) {
                    throw new RuntimeException("用户名已存在");
                }
                // 通过检查，更新
                user.setUsername(newUsername);
            }
        }

        // 如果传了 email，就更新
        if (newEmail != null && !newEmail.isBlank()) {
            // 逻辑：如果 新邮箱 不等于 旧邮箱
            if (!newEmail.equals(user.getEmail())) {
                // 再检查这个新邮箱是不是已经被注册了
                if (userRepository.existsByEmail(newEmail)) {
                    throw new RuntimeException("该邮箱已被注册");
                }
                // 通过检查，更新
                user.setEmail(newEmail);
            }
        }

        userRepository.save(user);
    }

    // 👇 【新增】修改密码
    public void updatePassword(Long userId, String oldPwd, String newPwd, String rePwd) {
        // 1. 校验两次新密码是否一致
        if (!newPwd.equals(rePwd)) {
            throw new RuntimeException("两次新密码输入不一致");
        }

        // 2. 查询用户
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 3. 校验旧密码是否正确
        // 注意：如果你使用了加密（如 BCrypt），这里需要用 passwordEncoder.matches()
        // 1. 校验旧密码 (用 matches)
        if (!passwordEncoder.matches(oldPwd, user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }

        // 2. 校验新旧密码是否相同 (用 matches，因为数据库里是密文)
        if (passwordEncoder.matches(newPwd, user.getPassword())) {
            throw new RuntimeException("新密码不能和旧密码相同");
        }

        // 5. 更新密码
        user.setPassword(newPwd); // 如果有加密，这里记得加密
        userRepository.save(user);
    }

    // 2. 重置密码逻辑
    public void resetPasswordByEmail(UserResetPwdDTO dto) {
        String email = dto.getEmail();
        String code = dto.getCode();
        String newPwd = dto.getNewPassword();

        // 校验验证码
        String correctCode = codeMap.get(email);
        if (correctCode == null || !correctCode.equals(code)) {
            throw new RuntimeException("验证码错误或已失效");
        }

        // 查用户并修改密码
        User user = userRepository.findByEmail(email); // 需要在 Repository 加这个方法
        if (user == null) { // 理论上前面 existsByEmail 校验过，这里兜底
            throw new RuntimeException("用户不存在");
        }

        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userRepository.save(user);

        // 用完即焚，清除验证码
        codeMap.remove(email);
    }

    // 👇 【新增】注销账号 (删号)
    // 👇 【最终修改版】注销账号 (删号)
    // 👇 修改后的注销账号
    // 👇 【最终完全体】注销账号：清理一切物理文件
    // 👇 【最终修正版】注销账号
    @org.springframework.transaction.annotation.Transactional
    public void deleteUser(Long userId) {
        // 1. 先查询用户
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 2. 清理头像文件
        if (user.getAvatar() != null) {
            FileUtil.deleteFile(user.getAvatar());
        }

        // 3. 遍历删除该用户所有图书的物理文件
        List<UserBook> books = user.getBooks();
        if (books != null && !books.isEmpty()) {
            for (UserBook book : books) {
                // 3.1 删除封面图片
                // 🔴 修改这里：用 getCoverPath()
                if (book.getCoverPath() != null) {
                    FileUtil.deleteFile(book.getCoverPath());
                }

                // 3.2 删除电子书源文件
                // 你的 UserBook 里字段叫 filePath，所以用 getFilePath() 是对的
                if (book.getFilePath() != null) {
                    FileUtil.deleteFile(book.getFilePath());
                }
            }
        }

        // 4. 删除数据库记录
        userRepository.deleteById(userId);
    }
}

