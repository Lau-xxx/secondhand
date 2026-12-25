package com.example.secondhand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.secondhand.common.BusinessException;
import com.example.secondhand.dto.request.TypeQueryRequest;
import com.example.secondhand.dto.request.TypeSaveRequest;
import com.example.secondhand.dto.response.PageResponse;
import com.example.secondhand.dto.response.TypeResponse;
import com.example.secondhand.entity.Type;
import com.example.secondhand.mapper.TypeMapper;
import com.example.secondhand.service.TypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 商品分类业务实现类
 */
@Service
public class TypeServiceImpl extends ServiceImpl<TypeMapper, Type> implements TypeService {

    @Autowired
    private TypeMapper typeMapper;

    /**
     * 查询普通用户可以查看的商品分类
     *
     * @return 商品分类列表
     */
    @Override
    public List<TypeResponse> listForUser() {
        LambdaQueryWrapper<Type> wrapper = new LambdaQueryWrapper<>();

        wrapper.eq(Type::getDelFlag, 0)
                .eq(Type::getStatus, 0)
                .orderByAsc(Type::getSort)
                .orderByAsc(Type::getId);

        return typeMapper.selectList(wrapper)
                .stream()
                .map(TypeResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * 管理员分页查询商品分类
     *
     * @param request 查询条件
     * @return 商品分类分页数据
     */
    @Override
    public PageResponse<TypeResponse> pageForAdmin(TypeQueryRequest request) {
        LambdaQueryWrapper<Type> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Type::getDelFlag, 0);

        // 如果请求不为空，并且关键词不为空白字符串，拼接模糊查询 name like '%关键词%'
        if (request != null && StringUtils.hasText(request.getKeyword())) {
            wrapper.like(Type::getName, request.getKeyword().trim());
        }

        // 如果传入状态参数，拼接状态条件
        if (request != null && request.getStatus() != null) {
            wrapper.eq(Type::getStatus, request.getStatus());
        }

        // 设置排序规则
        wrapper.orderByAsc(Type::getSort)
                .orderByAsc(Type::getId);

        // 处理分页参数，如果request为null，默认page=1，size=10
        long pageNumber = request == null ? 1 : request.getPage();
        long pageSize = request == null ? 10 : request.getSize();

        // MyBatis‑Plus分页对象，传入页码、页大小
        Page<Type> page = new Page<>(pageNumber, pageSize);
        // 执行分页查询，返回IPage分页对象，里面包含总条数、当前页数据
        IPage<Type> result = typeMapper.selectPage(page, wrapper);

        // 获取分页里面的记录List<Type>，流转换为DTO集合List<TypeResponse>
        List<TypeResponse> records = result.getRecords()
                .stream()
                .map(TypeResponse::from)
                .toList();

        // 组装统一分页返回对象：数据列表、总条数、当前页码、每页大小
        return PageResponse.of(
                records,
                result.getTotal(),
                result.getCurrent(),
                result.getSize()
        );
    }

    /**
     * 新增商品分类
     *
     * @param request 分类新增参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(TypeSaveRequest request) {
        // 参数校验
        validateRequest(request);

        String name = request.getName().trim(); // 去除名称前后空格
        if (existsName(name, null)) {
            throw new BusinessException(400, "商品分类名称已存在");
        }

        // 构建数据库实体Type
        Type type = new Type();
        type.setName(name);
        type.setIcon(trimToNull(request.getIcon())); // icon空字符串转null存入数据库
        type.setSort(request.getSort());
        type.setStatus(request.getStatus());
        type.setDelFlag(0); // 新增默认未逻辑删除

        int affectedRows = typeMapper.insert(type);
        if (affectedRows != 1) {
            throw new BusinessException(500, "商品分类新增失败");
        }
    }

    /**
     * 修改商品分类
     *
     * @param id 分类编号
     * @param request 分类修改参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, TypeSaveRequest request) {
        // 根据id查询分类，不存在或已删除，直接抛异常返回
        Type type = requireType(id);

        validateRequest(request); // 参数校验

        String name = request.getName().trim();
        // existsName第二个参数传入当前id：查询同名时排除自己这条记录，允许修改后名称和原来一样
        if (existsName(name, id)) {
            throw new BusinessException(400, "商品分类名称已存在");
        }

        // 把新参数覆盖到数据库实体对象
        type.setName(name);
        type.setIcon(trimToNull(request.getIcon()));
        type.setSort(request.getSort());
        type.setStatus(request.getStatus());

        // 根据主键id更新
        int affectedRows = typeMapper.updateById(type);
        if (affectedRows != 1) {
            throw new BusinessException(500, "商品分类修改失败");
        }
    }

    /**
     * 批量逻辑删除商品分类
     *
     * <p>删除操作只修改 del_flag 字段，不物理删除数据库记录。</p>
     *
     * @param ids 分类编号集合
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDelete(List<Long> ids) {
        // 判断id集合是否为空
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(400, "至少选择一个商品分类");
        }

        // LinkedHashSet去重，保留顺序；防止前端传重复id
        Set<Long> uniqueIdSet = new LinkedHashSet<>(ids);
        List<Long> uniqueIds = new ArrayList<>(uniqueIdSet);

        // 循环校验每一个id：调用requireType，只要任意一个id不存在或已删除，直接抛异常，整个批量操作回滚
        for (Long id : uniqueIds) {
            requireType(id);
        }

        // LambdaUpdateWrapper：专门做update更新条件构造器
        LambdaUpdateWrapper<Type> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(Type::getId, uniqueIds)
                .eq(Type::getDelFlag, 0)
                .set(Type::getDelFlag, 1);

        // 执行update，不需要传入实体对象，wrapper定义更新条件和更新字段
        int affectedRows = typeMapper.update(null, wrapper);
        // 校验受影响行数必须等于待删除id数量；少一条代表有数据异常，抛出异常事务回滚
        if (affectedRows != uniqueIds.size()) {
            throw new BusinessException(500, "商品分类批量删除失败");
        }
    }

    /**
     * 修改商品分类的显示状态。
     *
     * @param id 分类编号
     * @param status 显示状态，0表示显示，1表示隐藏
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDisplayStatus(Long id, Integer status) {
        // 参数校验 status只能是0或1
        if (!Objects.equals(status, 0) && !Objects.equals(status, 1)) {
            throw new BusinessException(400, "商品分类显示状态参数错误");
        }

        // 查询该分类是否存在未删除
        Type type = requireType(id);
        type.setStatus(status);

        // id主键更新
        int affectedRows = typeMapper.updateById(type);
        if (affectedRows != 1) {
            throw new BusinessException(500, "商品分类显示状态修改失败");
        }
    }

    /**
     * 校验商品分类保存参数
     *
     * @param request 分类请求参数
     */
    private void validateRequest(TypeSaveRequest request) {
        if (request == null) {
            throw new BusinessException(400, "商品分类参数不能为空");
        }

        // 分类名称不能空白
        if (!StringUtils.hasText(request.getName())) {
            throw new BusinessException(400, "商品分类名称不能为空");
        }

        // sort排序不能为null，不能小于0
        if (request.getSort() == null || request.getSort() < 0) {
            throw new BusinessException(400, "商品分类排序值参数错误");
        }

        // status只能0或1
        if (!Objects.equals(request.getStatus(), 0) && !Objects.equals(request.getStatus(), 1)) {
            throw new BusinessException(400, "商品分类显示状态参数错误");
        }
    }

    /**
     * 查询是否存在同名且未删除的商品分类
     *
     * @param name 分类名称
     * @param excludedId 修改时需要排除的分类编号
     * @return 是否存在同名分类
     */
    private boolean existsName(String name, Long excludedId) {
        LambdaQueryWrapper<Type> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Type::getName, name)
                .eq(Type::getDelFlag, 0); // 只查未删除的

        // excludedId不为null（修改场景），增加条件 id != excludedId，排除自身
        if (excludedId != null) {
            wrapper.ne(Type::getId, excludedId); // ne → not equal，不等于
        }

        // selectCount 查询匹配总记录数，大于0说明存在同名
        return typeMapper.selectCount(wrapper) > 0;
    }

    /**
     * 查询未被逻辑删除的商品分类
     *
     * @param id 分类编号
     * @return 商品分类实体
     */
    private Type requireType(Long id) {
        // id合法性校验
        if (id == null || id < 0) {
            throw new BusinessException(400, "商品分类编号参数错误");
        }

        LambdaQueryWrapper<Type> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Type::getId, id)
                .eq(Type::getDelFlag, 0); // 必须未逻辑删除

        Type type = typeMapper.selectOne(wrapper);
        // 查询不到记录，抛404业务异常
        if (type == null) {
            throw new BusinessException(404, "商品分类不存在");
        }
        return type;
    }

    /**
     * 清理文本参数
     *
     * @param value 原始文本
     * @return 清理后的文本，空字符串转换为 null
     */
    private String trimToNull(String value) {
        // 如果是空、空格字符串，返回null存入数据库
        if (!StringUtils.hasText(value)) {
            return null;
        }
        // 不为空去除前后空格返回
        return value.trim();
    }
}
