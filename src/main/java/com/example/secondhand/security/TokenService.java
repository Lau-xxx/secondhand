package com.example.secondhand.security;

import com.example.secondhand.common.BusinessException;
import com.example.secondhand.config.JwtProperties;
import com.example.secondhand.dto.response.LoginResponse;
import com.example.secondhand.dto.response.UserInfoResponse;
import com.example.secondhand.entity.SysAdmin;
import com.example.secondhand.entity.SysUser;
import com.example.secondhand.utils.JwtTokenUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import io.jsonwebtoken.JwtException;

import java.time.Duration;
import java.util.Set;
import java.util.UUID;

/**
 * 登录令牌服务
 *
 * 负责 JWT 令牌生成、Redis 登录状态保存、
 * Token 校验、刷新和退出登录。
 */
@Service
public class TokenService {
    /** Redis 登录会话前缀 */
    private static final String SESSION_PREFIX =
            "login:session:";

    /** Redis 账号会话索引前缀 */
    private static final String ACCOUNT_SESSION_INDEX_PREFIX =
            "login:session:index:";

    @Autowired
    private StringRedisTemplate redisTemplate;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private JwtTokenUtil jwtTokenUtil;
    @Autowired
    private JwtProperties jwtProperties;

    /**
     * 创建普通用户登录会话
     *
     * @param user 普通用户实体
     * @return 登录响应
     */
    public LoginResponse createLoginSession(SysUser user) {
        return issueTokens(LoginUser.from(user, null));
    }

    /**
     * 创建管理员登录会话
     *
     * @param admin 管理员实体
     * @return 登录响应
     */
    public LoginResponse createLoginSession(SysAdmin admin) {
        return issueTokens(LoginUser.from(admin, null));
    }

    /**
     * 发放 Access Token 和 Refresh Token
     *
     * @param source 登录用户基础信息
     * @return 登录响应
     */
    private LoginResponse issueTokens(LoginUser source) {
        // 生成唯一会话 ID，去掉 UUID 自带的横杠 `-`，作为本次登录会话唯一标识
        String sessionId = UUID.randomUUID().toString().replace("-", "");

        LoginUser loginUser = new LoginUser(
                sessionId,
                source.getUserId(),
                source.getUsername(),
                source.getNickname(),
                source.getAvatar(),
                source.getPhone(),
                source.getEmail(),
                source.getGender(),
                source.getAccountType(),
                source.getAdminRole()
        );

        // 把会话数据存入 Redis
        saveSession(loginUser);

        // 创建访问令牌
        String accessToken = jwtTokenUtil.createAccessToken(
                loginUser.getUserId(),
                sessionId,
                loginUser.getAccountType()
        );

        // 创建刷新令牌
        String refreshToken = jwtTokenUtil.createRefreshToken(
                loginUser.getUserId(),
                sessionId,
                loginUser.getAccountType()
        );

        return LoginResponse.builder()
                .tokenType("Bearer")
                .accessToken(accessToken)
                .accessExpiresIn(jwtProperties.getAccessExpireMinutes() * 60)
                .refreshToken(refreshToken)
                .refreshExpiresIn(jwtProperties.getRefreshExpireDays() * 24 * 60 * 60)
                .userInfo(UserInfoResponse.from(loginUser))
                .build();
    }

    /**
     * 校验访问令牌
     *
     * @param token Access Token
     * @return 当前登录用户
     */
    public LoginUser authenticateAccessToken(String token) {
        JwtTokenUtil.ParsedToken parsed = jwtTokenUtil.parse(token);

        // 校验令牌类型，必须是 AccessToken，不能拿刷新令牌访问业务接口
        if (!JwtTokenUtil.ACCESS_TOKEN.equals(parsed.tokenType())) {
            throw new BusinessException(401, "Token类型错误");
        }

        // 拿着 JWT 解析出来的 sessionId 去 Redis 查会话
        String json = redisTemplate.opsForValue().get(buildSessionKey(parsed.sessionId()));
        // 如果 Redis 里面这条会话不存在，直接判定登录失效
        if (json == null) {
            throw new BusinessException(401, "登录状态已过期，请重新登录");
        }

        // 二次校验安全：JWT 中的 userId 必须和 Redis 存储会话中的 userId 一致，防止篡改
        LoginUser loginUser = readLoginUser(json);

        if (!parsed.userId().equals(loginUser.getUserId())) {
            throw new BusinessException(401, "Token身份不匹配");
        }

        if (parsed.accountType() != loginUser.getAccountType()) {
            throw new BusinessException(401, "Token角色不匹配");
        }

        return loginUser;
    }

    /**
     * 使用 Refresh Token 刷新登录令牌
     *
     * <p>刷新过程中会删除旧登录会话，
     * 然后创建一个新的登录会话，因此旧 Access Token
     * 和旧 Refresh Token 会同时失效。</p>
     *
     * @param refreshToken Refresh Token
     * @return 新的登录响应
     */
    public LoginResponse refresh(String refreshToken) {
        JwtTokenUtil.ParsedToken parsed = jwtTokenUtil.parse(refreshToken);
        // 解析刷新令牌，校验令牌类型
        if (!JwtTokenUtil.REFRESH_TOKEN.equals(parsed.tokenType())) {
            throw new BusinessException(401, "请使用Refresh Token");
        }

        String sessionKey = buildSessionKey(parsed.sessionId());

        /*
         * 原子获取并删除旧会话，实现Refresh Token轮换。
         * 刷新后，旧Access Token和旧Refresh Token同时失效。
         */
        String json = redisTemplate.opsForValue().getAndDelete(sessionKey);
        if (json == null) {
            throw new BusinessException(401, "Refresh Token已过期或已被使用");
        }

        LoginUser loginUser = readLoginUser(json);

        removeSessionIndex(
                loginUser.getAccountType(),
                loginUser.getUserId(),
                parsed.sessionId()
        );

        if (!parsed.userId().equals(loginUser.getUserId())) {
            throw new BusinessException(401, "Token身份不匹配");
        }

        if (parsed.accountType() != loginUser.getAccountType()) {
            throw new BusinessException(401, "Token角色不匹配");
        }

        return issueTokens(loginUser);
    }

    /**
     * 根据 Refresh Token 退出登录
     *
     * <p>该方法具有幂等性，Refresh Token 无效、过期或已经退出时，
     * 不重复抛出异常。</p>
     *
     * @param refreshToken Refresh Token
     */
    public void logoutByRefreshToken(String refreshToken) {
        try {
            JwtTokenUtil.ParsedToken parsed = jwtTokenUtil.parse(refreshToken);
            if (!JwtTokenUtil.REFRESH_TOKEN.equals(parsed.tokenType())) {
                return;
            }

            String sessionKey = buildSessionKey(parsed.sessionId());
            redisTemplate.delete(sessionKey);

            removeSessionIndex(
                    parsed.accountType(),
                    parsed.userId(),
                    parsed.sessionId()
            );
        } catch (JwtException | IllegalArgumentException e) {
            /*
             * 退出接口设计为幂等操作：
             * Token 无效、过期或已经退出时，
             * 都不再重复抛出异常。
             */
        }
    }

    /**
     * 清除指定账号的全部登录会话
     *
     * <p>用于账号禁用、管理员角色修改、密码重置和账号逻辑删除。</p>
     *
     * @param accountType 账号类型
     * @param userId 账号编号
     */
    public void invalidateSessions(AccountType accountType, Long userId) {
        if (accountType == null || userId == null) {
            return;
        }

        // 构建Redis索引key：这个key对应的Set集合保存该用户下所有sessionId
        String indexKey = buildAccountSessionIndexKey(accountType, userId);
        // 从Redis Set中取出该用户全部的sessionId
        Set<String> sessionIds = redisTemplate.opsForSet().members(indexKey);

        // 如果查到session集合不为空
        if (sessionIds != null && !sessionIds.isEmpty()) {
            // 遍历每一个sessionId，删除对应的session数据
            for (String sessionId : sessionIds) {
                redisTemplate.delete(buildSessionKey(sessionId));
            }
        }

        // 删除保存sessionId集合的索引Set本身
        redisTemplate.delete(indexKey);
    }

    /**
     * 保存登录会话
     *
     * @param loginUser 当前登录用户
     */
    private void saveSession(LoginUser loginUser) {
        try {
            String json = objectMapper.writeValueAsString(loginUser);
            Duration ttl = Duration.ofDays(
                    jwtProperties.getRefreshExpireDays()
            );
            redisTemplate.opsForValue().set(
                    buildSessionKey(loginUser.getSessionId()),
                    json,
                    ttl
            );
            String indexKey = buildAccountSessionIndexKey(
                    loginUser.getAccountType(),
                    loginUser.getUserId()
            );
            redisTemplate.opsForSet().add(
                    indexKey,
                    loginUser.getSessionId()
            );
            redisTemplate.expire(indexKey, ttl);
        } catch (JsonProcessingException e) {
            throw new BusinessException(500, "保存登录状态失败");
        }
    }

    /**
     * 读取 Redis 中的登录用户
     *
     * @param json 登录用户 JSON 字符串
     * @return 登录用户对象
     */
    private LoginUser readLoginUser(String json) {
        try {
            return objectMapper.readValue(json, LoginUser.class);
        } catch (JsonProcessingException e) {
            throw new BusinessException(500, "读取登录状态失败");
        }
    }

    /**
     * 移除账号会话索引中的某个会话
     *
     * @param accountType 账号类型
     * @param userId 账号编号
     * @param sessionId 会话编号
     */
    private void removeSessionIndex(AccountType accountType, Long userId, String sessionId) {
        if (accountType == null || userId == null || sessionId == null) {
            return;
        }

        redisTemplate.opsForSet().remove(
                buildAccountSessionIndexKey(accountType, userId),
                sessionId
        );
    }

    /**
     * 构造登录会话 Redis Key
     *
     * @param sessionId 会话编号
     * @return Redis Key
     */
    private String buildSessionKey(String sessionId) {
        return SESSION_PREFIX + sessionId;
    }

    /**
     * 构造账号会话索引 Redis Key
     *
     * @param accountType 账号类型
     * @param userId 账号编号
     * @return Redis Key
     */
    private String buildAccountSessionIndexKey(AccountType accountType, Long userId) {
        return ACCOUNT_SESSION_INDEX_PREFIX
                + accountType.name()
                + ":"
                +userId;
    }
}
