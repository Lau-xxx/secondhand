package com.example.secondhand.utils;

import com.example.secondhand.config.JwtProperties;
import com.example.secondhand.security.AccountType;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 令牌工具类
 *
 * 负责生成、解析和校验 JWT。
 */
@Component
@RequiredArgsConstructor
public class JwtTokenUtil {
    /** 访问令牌（短期） */
    public static final String ACCESS_TOKEN = "access";
    /** 刷新令牌（长期） */
    public static final String REFRESH_TOKEN = "refresh";

    @Autowired
    private JwtProperties properties;

    /** 生成短期访问令牌 */
    public String createAccessToken(Long userId, String sessionId, AccountType accountType) {
        // 令牌过期时间
        Long expireMillis = properties.getAccessExpireMinutes() * 60 * 1000;
        return createToken(userId, sessionId, accountType, ACCESS_TOKEN, expireMillis);
    }

    /** 生成刷新令牌 */
    public String createRefreshToken(Long userId, String sessionId, AccountType accountType) {
        // 令牌过期时间
        Long expireMillis = properties.getRefreshExpireDays() * 24 * 60 * 60 * 1000;
        return createToken(userId, sessionId, accountType, REFRESH_TOKEN, expireMillis);
    }

    /** 创建令牌 */
    private String createToken(Long userId, String sessionId, AccountType accountType, String tokenType, Long expireMillis) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + expireMillis);

        return Jwts.builder()
                .setSubject(String.valueOf(userId))
                .claim("sid", sessionId)
                .claim("type", tokenType)
                .claim("accountType", accountType.name())
                .setIssuedAt(now)
                .setExpiration(expiration)
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * 解析和校验 Token
     * @param token
     * @return
     */
    public ParsedToken parse(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();

        Long userId = Long.valueOf(claims.getSubject());
        String sessionId = claims.get("sid", String.class);
        String tokenType = claims.get("type", String.class);
        String accountTypeValue = claims.get("accountType", String.class);

        if (sessionId == null || tokenType == null || accountTypeValue == null) {
            throw new IllegalArgumentException("Token缺少必要信息");
        }

        AccountType accountType;

        try {
            accountType = AccountType.valueOf(accountTypeValue);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Token角色错误");
        }

        return new ParsedToken(userId, sessionId, tokenType, accountType);
    }

    /**
     * 获取加密密钥
     * @return
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = properties.getSecret().getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * 解析的标记
     * 专门用来承载解析 token 之后得到的数据
     * @param userId
     * @param sessionId
     * @param tokenType
     */
    public record ParsedToken(Long userId, String sessionId, String tokenType, AccountType accountType) {

    }
}
