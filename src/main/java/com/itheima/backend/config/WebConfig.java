package com.itheima.backend.config;

import com.itheima.backend.interceptor.LoginInterceptor;
import com.itheima.backend.utils.FileUtil; // ✅ 引入刚才修改的 FileUtil
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private LoginInterceptor loginInterceptor;

    // 1. 配置拦截器
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/api/user/login", "/api/user/register")
                .excludePathPatterns("/auth/**", "/api/auth/**")
                .excludePathPatterns("/captcha", "/api/captcha")
                .excludePathPatterns("/uploads/**") // 放行静态资源，防止被拦截
                .excludePathPatterns("/error");
    }

    // 2. 【关键修复】配置静态资源映射
    // 告诉 Spring Boot：当遇到 /uploads/xxx 的网络请求时，去哪里找文件
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {

        // ✅ 核心修改：直接使用 FileUtil.BASE_PATH
        // 因为我们在 FileUtil 中已经做了本地和服务器环境的兼容
        // 加上 "file:" 前缀，Spring Boot 就会去本地硬盘绝对路径下寻找资源
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + FileUtil.BASE_PATH);
    }

    // 3. 全局 CORS 配置 (解决跨域问题)
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}