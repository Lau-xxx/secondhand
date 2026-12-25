package com.example.secondhand.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.secondhand.common.BusinessException;
import com.example.secondhand.dto.request.*;
import com.example.secondhand.dto.response.PageResponse;
import com.example.secondhand.dto.response.UserManageResponse;
import com.example.secondhand.entity.SysUser;
import com.example.secondhand.mapper.SysUserMapper;
import com.example.secondhand.security.AccountType;
import com.example.secondhand.security.LoginUser;
import com.example.secondhand.security.TokenService;
import com.example.secondhand.security.UserContext;
import com.example.secondhand.service.SysUserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class SysUserServiceImpl implements SysUserService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private TokenService tokenService;

    /**
     * 根据用户名查询普通用户
     *
     * <p>由于 {@code SysUser} 的 {@code delFlag} 配置了
     * {@code @TableLogic}，被逻辑删除的用户不会被查询出来。</p>
     *
     * @param username 登录用户名
     * @return 普通用户实体，查询不到时返回 null
     */
    @Override
    public SysUser findByUserName(String username) {
        if (!StringUtils.hasText(username)) {
            return null;
        }

        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username.trim())
                .eq(SysUser::getDelFlag, 0);
        return sysUserMapper.selectOne(wrapper);
    }

    /**
     * 注册普通用户
     *
     * @param request 用户注册请求参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterRequest request) {
        String username = request.getUsername().trim();
        String password = request.getPassword();

        // 检测用户名是否为空
        if (username.isBlank()) {
            throw new BusinessException(400, "用户名不能为空");
        }

        checkPasswordConfirmation(password, request.getConfirmPassword());
        checkPasswordLength(password);

        // 检测用户名是否存在
        if (findByUserName(username) != null) {
            throw new BusinessException(409, "用户名已存在");
        }

        // 对密码进行 BCrypt加密
        String encryptPassword = BCrypt.hashpw(password, BCrypt.gensalt());

        // 构建数据库实体
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(encryptPassword);
        user.setNickname(resolveNickname(request.getNickname(), username));
        user.setGender(0);
        user.setStatus(0);
        user.setDelFlag(0);

        try {
            int effectRows = sysUserMapper.insert(user);
            if (effectRows != 1) {
                throw new BusinessException(500, "用户注册失败");
            }
        } catch (DuplicateKeyException e) {
            // 防止并发请求注册同一个用户名
            throw new BusinessException(409, "用户名已存在");
        }
    }

    /**
     * 分页查询普通用户
     *
     * @param request 用户查询条件
     * @return 用户管理分页响应
     */
    @Override
    public PageResponse<UserManageResponse> pageForAdmin(UserQueryRequest request) {
        requireAdminOperator();

        UserQueryRequest query = request == null ? new UserQueryRequest() : request;

        // 校验时间范围：开始时间不能大于结束时间
        validateTimeRange(query.getCreateTimeStart(), query.getCreateTimeEnd());

        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getDelFlag, 0);

        // 如果传入关键词keyword，多字段or模糊查询：用户名 / 昵称 / 手机号 / 邮箱
        if (StringUtils.hasText(query.getKeyword())) {
            String keyword = query.getKeyword().trim();
            wrapper.and(condition -> condition
                    .like(SysUser::getUsername, keyword)
                    .or()
                    .like(SysUser::getNickname, keyword)
                    .or()
                    .like(SysUser::getPhone, keyword)
                    .or()
                    .like(SysUser::getEmail, keyword)
            );
        }

        // 如果前端传了账号状态，则加上状态条件筛选
        if (query.getStatus() != null) {
            wrapper.eq(SysUser::getStatus, query.getStatus());
        }

        // 创建时间 >= 起始时间
        if (query.getCreateTimeStart() != null) {
            wrapper.ge(SysUser::getCreateTime, query.getCreateTimeStart());
        }
        // 创建时间 <= 结束时间
        if (query.getCreateTimeEnd() != null) {
            wrapper.le(SysUser::getCreateTime, query.getCreateTimeEnd());
        }

        // 排序：先按创建时间倒序，再按ID倒序，新用户排在前面
        wrapper.orderByDesc(SysUser::getCreateTime)
                .orderByDesc(SysUser::getId);

        Page<SysUser> page = new Page<>(query.getPage(), query.getSize());
        Page<SysUser> result = sysUserMapper.selectPage(page, wrapper);

        // 实体转DTO：SysUser(数据库实体) → UserManageResponse(返回给前端的VO)
        List<UserManageResponse> records = result.getRecords()
                .stream()
                .map(UserManageResponse::from)
                .toList();

        return PageResponse.of(
                records,
                result.getTotal(),
                result.getPages(),
                result.getSize()
        );
    }

    /**
     * 查询普通用户详情
     *
     * @param id 用户编号
     * @return 用户管理响应对象
     */
    @Override
    public UserManageResponse getForAdmin(Long id) {
        requireAdminOperator();
        SysUser user = getExistingUser(id);
        return UserManageResponse.from(user);
    }

    /**
     * 修改普通用户基本资料
     *
     * <p>该方法不修改用户名、密码、状态和逻辑删除标记。</p>
     *
     * @param id 用户编号
     * @param request 用户修改请求参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateByAdmin(Long id, UserUpdateRequest request) {
        requireAdminOperator();

        if (request == null) {
            throw new BusinessException(400, "修改参数不能为空");
        }

        // 校验用户存在、未删除
        getExistingUser(id);

        SysUser updateUser = new SysUser();
        updateUser.setId(id);

        // 标记：是否有字段需要更新
        boolean changed = false;

        // 逐个判断前端传参，不为null才设置值，避免覆盖原有数据库null以外的值
        if (request.getNickname() != null) {
            updateUser.setNickname(request.getNickname().trim());
            changed = true;
        }
        if (request.getAvatar() != null) {
            updateUser.setAvatar(normalizeNullable(request.getAvatar()));
            changed = true;
        }
        if (request.getPhone() != null) {
            updateUser.setPhone(normalizeNullable(request.getPhone()));
            changed = true;
        }
        if (request.getEmail() != null) {
            updateUser.setEmail(normalizeNullable(request.getEmail()));
            changed = true;
        }
        if (request.getGender() != null) {
            updateUser.setGender(request.getGender());
            changed = true;
        }

        // 如果所有字段都没传，没有内容可修改，直接抛异常
        if (!changed) {
            throw new BusinessException(400, "没有需要修改的内容");
        }

        // MyBatis-Plus 根据id更新，只更新set进去的字段
        if (sysUserMapper.updateById(updateUser) != 1) {
            throw new BusinessException(500, "用户资料修改失败");
        }
    }

    /**
     * 修改普通用户账号状态
     *
     * <p>用户被禁用后，会同步清除该用户的 Redis 登录会话，
     * 使旧 Access Token 立即失效。</p>
     *
     * @param id 用户编号
     * @param request 用户状态请求参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatusByAdmin(Long id, UserStatusRequest request) {
        requireAdminOperator();

        if (request == null || request.getStatus() == null) {
            throw new BusinessException(400, "用户状态不能为空");
        }

        SysUser user = getExistingUser(id);
        Integer targetStatus = request.getStatus();

        // 新状态和当前状态一致，无需操作直接返回
        if (Objects.equals(user.getStatus(), targetStatus)) {
            return;
        }

        SysUser updateUser = new SysUser();
        updateUser.setId(id);
        updateUser.setStatus(targetStatus);

        if (sysUserMapper.updateById(updateUser) != 1) {
            throw new BusinessException(500, "用户状态修改失败");
        }

        // 如果是【禁用用户】，调用tokenService清除Redis里面该用户全部登录token，强制下线
        if (Objects.equals(targetStatus, 1)) {
            tokenService.invalidateSessions(AccountType.USER, id);
        }
    }

    /**
     * 重置普通用户密码
     *
     * <p>密码重置后，会同步清除该用户的全部 Redis 登录会话。</p>
     *
     * @param id 用户编号
     * @param request 重置密码请求参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPasswordByAdmin(Long id, UserResetPasswordRequest request) {
        requireAdminOperator();

        if (request == null) {
            throw new BusinessException(400, "重置密码参数不能为空");
        }

        getExistingUser(id);
        String newPassword = request.getNewPassword();

        // 校验两次密码输入一致
        checkPasswordConfirmation(newPassword, request.getConfirmPassword());
        // 校验密码字节长度（BCrypt限制最大72字节）
        checkPasswordLength(newPassword);

        SysUser updateUser = new SysUser();
        updateUser.setId(id);
        // BCrypt加盐哈希加密，不存明文密码
        updateUser.setPassword(BCrypt.hashpw(newPassword, BCrypt.gensalt()));

        if (sysUserMapper.updateById(updateUser) != 1) {
            throw new BusinessException(500, "用户密码重置失败");
        }

        // 重置密码之后，踢掉该用户所有登录会话，旧token失效，需要重新登录
        tokenService.invalidateSessions(AccountType.USER, id);
    }

    /**
     * 逻辑删除普通用户
     *
     * <p>不会物理删除用户记录，MyBatis-Plus 会将
     * {@code del_flag} 修改为1。</p>
     *
     * @param id 用户编号
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByAdmin(Long id) {
        requireAdminOperator();
        getExistingUser(id);

        if (sysUserMapper.deleteById(id) != 1) {
            throw new BusinessException(500, "用户删除失败");
        }

        // 删除用户，踢下线所有会话
        tokenService.invalidateSessions(AccountType.USER, id);
    }

    /**
     * 获取当前管理员并校验管理员身份
     *
     * @return 当前登录管理员
     */
    private LoginUser requireAdminOperator() {
        LoginUser loginUser = UserContext.requireLogin();
        if (loginUser.getAccountType() != AccountType.ADMIN) {
            throw new BusinessException(403, "只有管理员可以管理用户");
        }

        return loginUser;
    }

    /**
     * 校验分页查询时间范围
     *
     * @param start 开始时间
     * @param end 结束时间
     */
    private void validateTimeRange(LocalDateTime start, LocalDateTime end) {
        if (start != null && end != null && start.isAfter(end)) {
            throw new BusinessException(400, "开始时间不能晚于结束时间");
        }
    }

    /**
     * 查询未逻辑删除的用户
     *
     * @param id 用户编号
     * @return 用户实体
     */
    private SysUser getExistingUser(Long id) {
        if (id == null) {
            throw new BusinessException(400, "用户编号不能为空");
        }

        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getId, id)
                .eq(SysUser::getDelFlag, 0);

        SysUser user = sysUserMapper.selectOne(wrapper);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        return user;
    }

    /**
     * 标准化用户名
     *
     * @param username 原始用户名
     * @return 去除首尾空格后的用户名
     */
    private String normalizeUsername(String username) {
        return username == null ? null : username.trim();
    }

    /**
     * 处理可为空的字符串字段。
     *
     * @param value 原始字符串
     * @return 空字符串转换为 null 后的结果
     */
    private String normalizeNullable(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }

    /**
     * 处理默认昵称
     * 如果昵称为空，默认使用用户名
     * @param nickname 请求昵称
     * @param username 用户名
     * @return 最终保存的昵称
     */
    private String resolveNickname(String nickname, String username) {
        if (!StringUtils.hasText(nickname)) {
            return username;
        }

        return nickname.trim();
    }

    /**
     * 校验两次密码是否一致
     *
     * @param password 密码
     * @param confirmPassword 确认密码
     */
    private void checkPasswordConfirmation(String password, String confirmPassword) {
        if (!Objects.equals(password, confirmPassword)) {
            throw new BusinessException(400, "两次输入的密码不一致");
        }
    }

    /**
     * 校验 BCrypt 支持的密码字节长度
     *
     * @param password 原始密码
     */
    private void checkPasswordLength(String password) {
        if (password == null) {
            throw new BusinessException(400, "密码不能为空");
        }

        int passwordBytes = password.getBytes(StandardCharsets.UTF_8).length;

        if (passwordBytes > 72) {
            throw new BusinessException(400, "密码长度不能超过72字节");
        }
    }
}
