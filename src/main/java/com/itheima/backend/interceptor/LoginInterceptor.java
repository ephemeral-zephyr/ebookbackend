package com.itheima.backend.interceptor;

import com.itheima.backend.utils.BaseContext;
import com.itheima.backend.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 放行 OPTIONS 预检请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 1. 获取 Authorization 头
        String token = request.getHeader("Authorization");

        // 2. 校验是否为空或格式不对
        if (!StringUtils.hasLength(token) || !token.startsWith("Bearer ")) {
            response.setStatus(401);
            return false;
        }

        // 3. 截取 Token
        token = token.substring(7);

        try {
            // 4. 解析 Token
            Claims claims = JwtUtils.parseToken(token);

            // 转换 ID 类型 (确保是 Long)
            String idStr = claims.get("id").toString();
            Long userId = Long.valueOf(idStr);

            // ✅ 【关键修复 1】：存入 ThreadLocal (给 UserController 用)
            BaseContext.setCurrentId(userId);

            // ✅ 【关键修复 2】：存入 Request 属性 (给 BookController, SettingController 用)
            // 这行代码解决了 400 Bad Request 错误！
            request.setAttribute("userId", userId);

            return true;
        } catch (Exception e) {
            // 解析失败或 Token 过期
            response.setStatus(401);
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 请求结束，清理 ThreadLocal 防止内存泄漏
        BaseContext.removeCurrentId();
    }
}