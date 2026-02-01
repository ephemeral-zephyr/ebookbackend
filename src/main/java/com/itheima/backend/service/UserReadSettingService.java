package com.itheima.backend.service;

import com.itheima.backend.entity.UserReadSetting;
import com.itheima.backend.repository.UserReadSettingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserReadSettingService {

    @Autowired
    private UserReadSettingRepository repository;

    public UserReadSetting get(Long userId) {
        // 如果查不到，就返回一个新的空对象（或者带有默认值的对象）
        return repository.findById(userId).orElse(new UserReadSetting());
    }

    public void update(Long userId, UserReadSetting setting) {
        setting.setUserId(userId); // 强制绑定当前用户

        // 如果数据库里已经有记录，我们需要“合并”数据
        // 防止前端只传了 {theme: 'dark'} 导致把 fontSize 覆盖成 null
        Optional<UserReadSetting> oldOpt = repository.findById(userId);
        if (oldOpt.isPresent()) {
            UserReadSetting old = oldOpt.get();
            if (setting.getTheme() != null) old.setTheme(setting.getTheme());
            if (setting.getFontFamily() != null) old.setFontFamily(setting.getFontFamily());
            if (setting.getFontSize() != null) old.setFontSize(setting.getFontSize());
            if (setting.getLineHeight() != null) old.setLineHeight(setting.getLineHeight());
            if (setting.getFontWeight() != null) old.setFontWeight(setting.getFontWeight());
            if (setting.getViewMode() != null) old.setViewMode(setting.getViewMode());
            if (setting.getBrightness() != null) old.setBrightness(setting.getBrightness());
            // 在 update 方法中增加：
            if (setting.getCustomBackgroundColor() != null) old.setCustomBackgroundColor(setting.getCustomBackgroundColor());
            if (setting.getCustomTextColor() != null) old.setCustomTextColor(setting.getCustomTextColor());
            repository.save(old);
        } else {
            // 第一次保存，直接存
            repository.save(setting);
        }
    }
}