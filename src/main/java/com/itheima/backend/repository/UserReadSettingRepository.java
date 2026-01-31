package com.itheima.backend.repository;

import com.itheima.backend.entity.UserReadSetting;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserReadSettingRepository extends JpaRepository<UserReadSetting, Long> {
}