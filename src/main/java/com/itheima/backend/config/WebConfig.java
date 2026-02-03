package com.itheima.backend.config;

import com.itheima.backend.interceptor.LoginInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry; // 1. 引入 CORS
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry; // 2. 引入资源处理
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
                // 👇 【修改这里】同时放行两种写法，万无一失
                .excludePathPatterns("/auth/**", "/api/auth/**")
                .excludePathPatterns("/user/**", "/api/user/**") // 建议把 user 也加上双保险
                .excludePathPatterns("/captcha", "/api/captcha") // 防止旧路径问题
                .excludePathPatterns("/uploads/**")
                .excludePathPatterns("/error");
    }

    // 2. 【关键修复】配置静态资源映射
    // 告诉 Spring Boot：当访问 /uploads/xxx 时，去硬盘的 uploads 文件夹找
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 获取项目根目录 (例如 D:/code/ebook/backend)
        String projectPath = System.getProperty("user.dir");

        // 映射配置
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + projectPath + "/uploads/");
    }

    // 3. 【关键修复】全局 CORS 配置
    // @CrossOrigin 只管 Controller，不管静态资源。下载文件是直接访问资源，必须在这里配。
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // 允许所有路径
                .allowedOriginPatterns("*") // 允许所有来源 (Vue 前端)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}