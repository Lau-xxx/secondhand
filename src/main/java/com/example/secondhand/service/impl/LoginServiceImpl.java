package com.example.secondhand.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.example.secondhand.common.BusinessException;
import com.example.secondhand.dto.request.LoginRequest;
import com.example.secondhand.dto.response.LoginResponse;
import com.example.secondhand.dto.response.UserInfoResponse;
import com.example.secondhand.entity.SysAdmin;
import com.example.secondhand.entity.SysUser;
import com.example.secondhand.mapper.SysAdminMapper;
import com.example.secondhand.mapper.SysUserMapper;
import com.example.secondhand.security.AccountType;
import com.example.secondhand.security.LoginUser;
import com.example.secondhand.security.TokenService;
import com.example.secondhand.security.UserContext;
import com.example.secondhand.service.LoginService;
import com.example.secondhand.service.SysAdminService;
import com.example.secondhand.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 登录业务实现类
 *
 * 负责用户查询、账号状态判断、密码校验
 * 以及登录会话创建。
 */
@Service
public class LoginServiceImpl implements LoginService {

    @Autowired
    private SysUserService sysUserService;
    @Autowired
    private SysAdminService sysAdminService;
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private SysAdminMapper sysAdminMapper;
    @Autowired
    private TokenService tokenService;

    /**
     * 登录主方法
     * @param request
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginResponse login(LoginRequest request) {
        String username = request.getUsername().trim();

        if (request.getAccountType() == AccountType.USER) {
            return loginUser(username, request.getPassword());
        }

        if (request.getAccountType() == AccountType.ADMIN) {
            return loginAdmin(username, request.getPassword());
        }
        throw new BusinessException(400, "登录角色错误");
    }

    /**
     * 普通用户登录私有方法
     * @param username
     * @param password
     * @return
     */
    private LoginResponse loginUser(String username, String password) {
        SysUser user = sysUserService.findByUserName(username);

        if (user == null) {
            throw new BusinessException(401, "用户名或密码错误");
        }

        checkStatus(user.getStatus());
        checkPassword(password, user.getPassword());

        updateUserLastLoginTime(user.getId());

        return tokenService.createLoginSession(user);
    }

    /**
     * 管理员登录私有方法
     * @param username
     * @param password
     * @return
     */
    private LoginResponse loginAdmin(String username, String password) {
        SysAdmin admin = sysAdminService.findByUsername(username);

        if (admin == null) {
            throw new BusinessException(401, "用户名或密码错误");
        }

        checkStatus(admin.getStatus());
        checkPassword(password, admin.getPassword());

        updateAdminLastLoginTime(admin.getId());

        return tokenService.createLoginSession(admin);
    }

    /**
     * 账号状态校验
     * @param status
     */
    private void checkStatus(Integer status) {
        if (!Integer.valueOf(0).equals(status)) {
            throw new BusinessException(403, "账号已被禁用");
        }
    }

    /**
     * BCrypt 密码校验核心
     * @param rawPassword
     * @param encodedPassword
     */
    private void checkPassword(String rawPassword, String encodedPassword) {
        try {
            if (!BCrypt.checkpw(rawPassword, encodedPassword)) {
                throw new BusinessException(401, "用户名或密码错误");
            }
        } catch (IllegalArgumentException e) {
            throw new BusinessException(500, "用户密码数据异常");
        }
    }

    /**
     * 更新普通用户最后登录时间
     */
    private void updateUserLastLoginTime(Long userId) {
        SysUser updateUser = new SysUser();
        updateUser.setId(userId);
        updateUser.setLastLoginTime(LocalDateTime.now());

        int effectRows = sysUserMapper.updateById(updateUser);
        if (effectRows != 1) {
            throw new BusinessException(500, "更新登录时间失败");
        }
    }

    /**
     * 更新管理员最后登录时间
     */
    private void updateAdminLastLoginTime(Long userId) {
        SysAdmin updateAdmin = new SysAdmin();
        updateAdmin.setId(userId);
        updateAdmin.setLastLoginTime(LocalDateTime.now());

        int effectRows = sysAdminMapper.updateById(updateAdmin);
        if (effectRows != 1) {
            throw new BusinessException(500, "更新登录时间失败");
        }
    }

    /**
     * 刷新令牌方法
     * 业务功能：accessToken 短期令牌过期之后，前端拿着 refreshToken 长令牌，换取全新的 accessToken，实现免重复登录
     * @param refreshToken
     * @return
     */
    @Override
    public LoginResponse refresh(String refreshToken) {
        return tokenService.refresh(refreshToken);
    }

    /**
     * 登出方法
     */
    @Override
    public void logout(String refreshToken) {
        tokenService.logoutByRefreshToken(refreshToken);
    }

    /**
     * 获取当前登录用户信息
     * @return
     */
    @Override
    public UserInfoResponse getCurrentUser() {
        LoginUser loginUser = UserContext.requireLogin();
        return UserInfoResponse.from(loginUser);
    }
}
