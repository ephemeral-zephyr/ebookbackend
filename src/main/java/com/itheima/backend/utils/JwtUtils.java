package com.itheima.backend.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class JwtUtils {
    // 密钥 (实际开发中应该放在配置文件里，不要硬编码)
    private static final String SECRET_KEY = "MyEbookReaderSecretKeyDoNotShare";
    // 过期时间 (7天)
    private static final long EXPIRATION_TIME = 1000 * 60 * 60 * 24 * 7;

    // 生成 Token
    public static String generateToken(Long userId, String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", userId);
        claims.put("username", username);

        return Jwts.builder()
                .setClaims(claims)
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
                .compact();
    }

    // 解析 Token 获取 Claims
    public static Claims parseToken(String token) {
        return Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(token)
                .getBody();
    }

    // 验证并获取 UserId
    public static Long getUserId(String token) {
        try {
            Claims claims = parseToken(token);
            return Long.parseLong(claims.get("id").toString());
        } catch (Exception e) {
            return null; // 解析失败
        }
    }
}