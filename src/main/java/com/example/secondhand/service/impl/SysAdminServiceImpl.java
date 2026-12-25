package com.example.secondhand.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.secondhand.common.BusinessException;
import com.example.secondhand.dto.request.AdminCreateRequest;
import com.example.secondhand.dto.request.AdminQueryRequest;
import com.example.secondhand.dto.request.AdminResetPasswordRequest;
import com.example.secondhand.dto.request.AdminRoleRequest;
import com.example.secondhand.dto.request.AdminStatusRequest;
import com.example.secondhand.dto.request.AdminUpdateRequest;
import com.example.secondhand.dto.response.AdminManageResponse;
import com.example.secondhand.dto.response.PageResponse;
import com.example.secondhand.entity.SysAdmin;
import com.example.secondhand.mapper.SysAdminMapper;
import com.example.secondhand.security.AccountType;
import com.example.secondhand.security.AdminRole;
import com.example.secondhand.security.LoginUser;
import com.example.secondhand.security.TokenService;
import com.example.secondhand.security.UserContext;
import com.example.secondhand.service.SysAdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 管理员业务实现类
 *
 * <p>管理员管理操作仅允许超级管理员执行。
 * 普通管理员仍然可以使用商品、公告、分类等既有后台功能，
 * 但不能管理管理员账号。</p>
 */
@Service
public class SysAdminServiceImpl implements SysAdminService {
    @Autowired
    private SysAdminMapper sysAdminMapper;

    @Autowired
    private TokenService tokenService;

    /**
     * 根据用户名查询管理员
     *
     * @param username 管理员用户名
     * @return 管理员实体，查询不到时返回 null
     */
    public SysAdmin findByUsername(String username) {
        if (!StringUtils.hasText(username)) {
            return null;
        }

        LambdaQueryWrapper<SysAdmin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysAdmin::getUsername, username.trim())
                .eq(SysAdmin::getDelFlag, 0);

        return sysAdminMapper.selectOne(wrapper);
    }

    /**
     * 分页查询管理员
     *
     * @param request 管理员查询条件
     * @return 管理员分页响应
     */
    @Override
    public PageResponse<AdminManageResponse> pageForAdmin(AdminQueryRequest request) {
        // 校验：必须超级管理员才能查
        requireSuperAdmin();
        AdminQueryRequest query = request == null ? new AdminQueryRequest() : request;

        // 校验时间区间：开始不能大于结束
        validateTimeRange(query.getCreateTimeStart(), query.getCreateTimeEnd());

        LambdaQueryWrapper<SysAdmin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysAdmin::getDelFlag, 0);

        // 关键词搜索：用户名 或者 昵称 模糊匹配
        if (StringUtils.hasText(query.getKeyword())) {
            String keyword = query.getKeyword().trim();
            wrapper.and(condition -> condition
                    .like(SysAdmin::getUsername, keyword)
                    .or()
                    .like(SysAdmin::getNickname, keyword)
            );
        }

        // 角色筛选
        if (StringUtils.hasText(query.getRole())) {
            // 字符串转枚举
            AdminRole role = parseRole(query.getRole());
            wrapper.eq(SysAdmin::getRole, role);
        }

        // 账号状态筛选
        if (query.getStatus() != null) {
            wrapper.eq(SysAdmin::getStatus, query.getStatus());
        }

        // 创建时间范围：>=开始时间，<=结束时间
        if (query.getCreateTimeStart() != null) {
            wrapper.ge(SysAdmin::getCreateTime, query.getCreateTimeStart());
        }
        if (query.getCreateTimeEnd() != null) {
            wrapper.le(SysAdmin::getCreateTime, query.getCreateTimeEnd());
        }

        // 排序：创建时间倒序，id倒序
        wrapper.orderByDesc(SysAdmin::getCreateTime)
                .orderByDesc(SysAdmin::getId);

        Page<SysAdmin> page = new Page<>(query.getPage(), query.getSize());
        Page<SysAdmin> result = sysAdminMapper.selectPage(page, wrapper);

        // 实体 SysAdmin → VO AdminManageResponse DTO转换
        List<AdminManageResponse> records = result.getRecords()
                .stream()
                .map(AdminManageResponse::from)
                .toList();

        // 组装统一分页返回对象
        return PageResponse.of(
                records,
                result.getTotal(),
                result.getCurrent(),
                result.getSize()
        );
    }

    /**
     * 查询管理员详情
     *
     * @param id 管理员编号
     * @return 管理员管理响应对象
     */
    @Override
    public AdminManageResponse getForAdmin(Long id) {
        requireSuperAdmin();
        SysAdmin admin = getExistingAdmin(id);
        // 实体转VO返回
        return AdminManageResponse.from(admin);
    }

    /**
     * 创建管理员
     *
     * <p>管理员不能自行注册，只能由超级管理员创建。</p>
     *
     * @param request 管理员创建请求参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(AdminCreateRequest request) {
        requireSuperAdmin();

        if (request == null) {
            throw new BusinessException(400, "管理员参数不能为空");
        }

        String username = normalizeUsername(request.getUsername()); // 用户名去首尾空格
        String password = request.getPassword();

        if (!StringUtils.hasText(username)) {
            throw new BusinessException(400, "管理员用户名不能为空");
        }

        // 校验两次密码是否一致
        checkPasswordConfirmation(password, request.getConfirmPassword());
        // BCrypt限制：不能超过72字节
        checkPasswordLength(password);

        if (findByUsername(username) != null) {
            throw new BusinessException(409, "管理员用户名已存在");
        }

        AdminRole role = parseRole(request.getRole()); // 角色字符串转枚举
        SysAdmin admin = new SysAdmin();
        admin.setUsername(username);
        admin.setPassword(BCrypt.hashpw(password, BCrypt.gensalt())); // BCrypt加盐加密密码
        admin.setNickname(resolveNickname(request.getNickname(), username)); // 昵称为空默认用用户名
        admin.setRole(role.getValue());
        admin.setStatus(0); // 默认启用状态
        admin.setDelFlag(0); // 未删除

        try {
            if (sysAdminMapper.insert(admin) != 1) {
                throw new BusinessException(500, "管理员创建失败");
            }
        } catch (DuplicateKeyException exception) {
            // 数据库唯一索引冲突兜底，防止并发创建同名用户
            throw new BusinessException(409, "管理员用户名已存在");
        }
    }

    /**
     * 修改管理员基本资料
     *
     * <p>该方法不修改管理员用户名、密码、角色和状态。</p>
     *
     * @param id 管理员编号
     * @param request 管理员修改请求参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateByAdmin(Long id, AdminUpdateRequest request) {
        requireSuperAdmin();
        if (request == null) {
            throw new BusinessException(400, "修改参数不能为空");
        }
        // 校验管理员id存在
        getExistingAdmin(id);

        SysAdmin updateAdmin = new SysAdmin();
        updateAdmin.setId(id);

        // 标记是否有字段需要更新
        boolean changed = false;

        // 设置昵称，空字符串转为null
        if (request.getNickname() != null) {
            updateAdmin.setNickname(normalizeNullable(request.getNickname()));
            changed = true;
        }
        // 设置头像，空字符串转为null
        if (request.getAvatar() != null) {
            updateAdmin.setAvatar(normalizeNullable(request.getAvatar()));
            changed = true;
        }

        if (!changed) {
            throw new BusinessException(400, "没有需要修改的内容");
        }

        if (sysAdminMapper.updateById(updateAdmin) != 1) {
            throw new BusinessException(500, "管理员资料修改失败");
        }
    }

    /**
     * 修改管理员角色
     *
     * <p>只有超级管理员可以执行。
     * 不能把系统中最后一个正常超级管理员降级。</p>
     *
     * @param id 管理员编号
     * @param request 管理员角色请求参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRole(Long id, AdminRoleRequest request) {
        // 获取当前操作的超管
        LoginUser operator = requireSuperAdmin();

        if (request == null) {
            throw new BusinessException(400, "角色参数不能为空");
        }

        SysAdmin target = getExistingAdmin(id);
        AdminRole targetRole = parseRole(request.getRole());
        AdminRole currentRole = parseRole(target.getRole());

        if (Objects.equals(currentRole, targetRole)) {
            return; // 新旧角色一样，直接返回，不操作数据库
        }

        if (Objects.equals(operator.getUserId(), id)) {
            throw new BusinessException(400, "不能修改自己的管理员角色");
        }

        // 安全规则：如果要把仅剩1个可用超管降级为普通管理员，禁止操作
        if (currentRole == AdminRole.SUPER_ADMIN
                && targetRole == AdminRole.ADMIN
                && countEnabledSuperAdmins() <= 1) {
            throw new BusinessException(400, "系统至少需要保留一个正常超级管理员");
        }

        SysAdmin updateAdmin = new SysAdmin();
        updateAdmin.setId(id);
        updateAdmin.setRole(targetRole.getValue());

        if (sysAdminMapper.updateById(updateAdmin) != 1) {
            throw new BusinessException(500, "管理员角色修改失败");
        }

        // 踢掉该账号所有登录会话，重新登录才生效
        tokenService.invalidateSessions(AccountType.ADMIN, id);
    }

    /**
     * 修改管理员账号状态
     *
     * <p>禁用管理员后立即清除其 Redis 登录会话。</p>
     *
     * @param id 管理员编号
     * @param request 管理员状态请求参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, AdminStatusRequest request) {
        LoginUser operator = requireSuperAdmin();

        if (request == null || request.getStatus() == null) {
            throw new BusinessException(400, "管理员状态不能为空");
        }

        SysAdmin target = getExistingAdmin(id);
        Integer targetStatus = request.getStatus();

        if (Objects.equals(target.getStatus(), targetStatus)) {
            return; // 状态没变直接返回
        }

        // 不能禁用自己
        if (Objects.equals(operator.getUserId(), id) && Objects.equals(targetStatus, 1)) {
            throw new BusinessException(400, "不能禁用自己的管理员账号");
        }

        // 不能禁用系统最后一个可用超级管理员
        AdminRole currentRole = parseRole(target.getRole());
        if (currentRole == AdminRole.SUPER_ADMIN
                && Objects.equals(targetStatus, 1)
                && countEnabledSuperAdmins() <= 1) {
            throw new BusinessException(400, "系统至少需要保留一个正常超级管理员");
        }

        SysAdmin updateAdmin = new SysAdmin();
        updateAdmin.setId(id);
        updateAdmin.setStatus(targetStatus);

        if (sysAdminMapper.updateById(updateAdmin) != 1) {
            throw new BusinessException(500, "管理员状态修改失败");
        }

        if (Objects.equals(targetStatus, 1)) {
            // 禁用账号，清除Redis会话
            tokenService.invalidateSessions(AccountType.ADMIN, id);
        }
    }

    /**
     * 重置管理员密码
     *
     * <p>密码重置后立即清除该管理员的全部登录会话。</p>
     *
     * @param id 管理员编号
     * @param request 管理员密码请求参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(Long id, AdminResetPasswordRequest request) {
        requireSuperAdmin();
        if (request == null) {
            throw new BusinessException(400, "重置密码参数不能为空");
        }
        // 校验管理员存在
        getExistingAdmin(id);

        String newPassword = request.getNewPassword();
        checkPasswordConfirmation(newPassword, request.getConfirmPassword()); // 两次密码一致
        checkPasswordLength(newPassword); // 校验BCrypt 72字节限制

        SysAdmin updateAdmin = new SysAdmin();
        updateAdmin.setId(id);
        updateAdmin.setPassword(BCrypt.hashpw(newPassword, BCrypt.gensalt()));

        if (sysAdminMapper.updateById(updateAdmin) != 1) {
            throw new BusinessException(500, "管理员密码重置失败");
        }

        // 重置密码后踢下线
        tokenService.invalidateSessions(AccountType.ADMIN, id);
    }

    /**
     * 逻辑删除管理员
     *
     * <p>不能删除当前登录管理员，也不能删除系统中最后一个
     * 正常超级管理员。</p>
     *
     * @param id 管理员编号
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByAdmin(Long id) {
        LoginUser operator = requireSuperAdmin();
        SysAdmin target = getExistingAdmin(id);

        if (Objects.equals(operator.getUserId(), id)) {
            throw new BusinessException(400, "不能删除当前登录管理员");
        }

        // 不能删除系统最后一个可用超级管理员
        AdminRole currentRole = parseRole(target.getRole());
        if (currentRole == AdminRole.SUPER_ADMIN
                && Objects.equals(target.getStatus(), 0)
                && countEnabledSuperAdmins() <= 1) {
            throw new BusinessException(400, "系统至少需要保留一个正常超级管理员");
        }

        if (sysAdminMapper.deleteById(id) != 1) {
            throw new BusinessException(500, "管理员删除失败");
        }

        // 删除踢下线
        tokenService.invalidateSessions(AccountType.ADMIN, id); // 删除踢下线
    }

    /**
     * 校验当前操作者是否为超级管理员
     *
     * @return 当前登录的超级管理员
     */
    private LoginUser requireSuperAdmin() {
        LoginUser loginUser = UserContext.requireLogin();

        if (loginUser.getAccountType() != AccountType.ADMIN) {
            throw new BusinessException(403, "只有管理员可以执行该操作");
        }

        if (!AdminRole.SUPER_ADMIN.matches(loginUser.getAdminRole())) {
            throw new BusinessException(403, "只有超级管理员可以执行该操作");
        }

        return loginUser;
    }

    /**
     * 查询未逻辑删除的管理员
     *
     * @param id 管理员编号
     * @return 管理员实体
     */
    private SysAdmin getExistingAdmin(Long id) {
        if (id == null) {
            throw new BusinessException(400, "管理员编号不能为空");
        }

        LambdaQueryWrapper<SysAdmin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysAdmin::getId, id)
                .eq(SysAdmin::getDelFlag, 0);

        SysAdmin admin = sysAdminMapper.selectOne(wrapper);

        if (admin == null) {
            throw new BusinessException(404, "管理员不存在");
        }

        return admin;
    }

    /**
     * 统计正常状态的超级管理员数量
     *
     * @return 正常超级管理员数量
     */
    private long countEnabledSuperAdmins() {
        LambdaQueryWrapper<SysAdmin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysAdmin::getRole, AdminRole.SUPER_ADMIN.getValue())
                .eq(SysAdmin::getStatus, 0)
                .eq(SysAdmin::getDelFlag, 0);

        return sysAdminMapper.selectCount(wrapper);
    }

    /**
     * 解析管理员角色
     *
     * @param role 角色字符串
     * @return 管理员角色枚举
     */
    private AdminRole parseRole(String role) {
        try {
            return AdminRole.fromValue(role);
        } catch (IllegalArgumentException exception) {
            throw new BusinessException(400, "管理员角色参数错误");
        }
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
     * 处理可为空的字符串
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
     *
     * @param nickname 请求昵称
     * @param username 管理员用户名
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
    private void checkPasswordConfirmation(String password, String confirmPassword
    ) {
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

        int passwordBytes = password
                .getBytes(StandardCharsets.UTF_8)
                .length;

        if (passwordBytes > 72) {
            throw new BusinessException(400, "密码长度不能超过72字节");
        }
    }

    /**
     * 校验分页查询时间范围
     *
     * @param start 开始时间
     * @param end 结束时间
     */
    private void validateTimeRange(LocalDateTime start, LocalDateTime end
    ) {
        if (start != null && end != null && start.isAfter(end)) {
            throw new BusinessException(400, "开始时间不能晚于结束时间");
        }
    }
}
