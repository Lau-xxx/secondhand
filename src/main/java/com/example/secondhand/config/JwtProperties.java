package com.example.secondhand.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT 配置属性
 * 用于读取 application.yml 中的 jwt 配置。
 */
@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    /**
     * 读取密钥(secret)
     */
    private String secret;

    /**
     * 读取访问过期分钟(access-expire-minutes)
     */
    private Long accessExpireMinutes;

    /**
     * 读取刷新过期天数(refresh-expire-days)
     */
    private Long refreshExpireDays;
}
