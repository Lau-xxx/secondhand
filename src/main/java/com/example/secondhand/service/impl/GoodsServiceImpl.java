package com.example.secondhand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.secondhand.common.BusinessException;
import com.example.secondhand.constant.GoodsConstants;
import com.example.secondhand.dto.request.GoodsQueryRequest;
import com.example.secondhand.dto.request.GoodsSaveRequest;
import com.example.secondhand.dto.request.GoodsStatusRequest;
import com.example.secondhand.dto.response.GoodsResponse;
import com.example.secondhand.dto.response.PageResponse;
import com.example.secondhand.entity.Goods;
import com.example.secondhand.entity.Type;
import com.example.secondhand.mapper.GoodsMapper;
import com.example.secondhand.mapper.TypeMapper;
import com.example.secondhand.security.AccountType;
import com.example.secondhand.security.LoginUser;
import com.example.secondhand.security.UserContext;
import com.example.secondhand.service.GoodsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;

/**
 * 商品业务实现类
 */
@Service
public class GoodsServiceImpl extends ServiceImpl<GoodsMapper, Goods> implements GoodsService {

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private TypeMapper typeMapper;

    /**
     * 查询前台在售商品
     *
     * @param request 商品查询条件
     * @return 商品分页数据
     */
    @Override
    public PageResponse<GoodsResponse> pageForUser(GoodsQueryRequest request) {
        GoodsQueryRequest query = request == null ? new GoodsQueryRequest() : request;
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        // 条件：未逻辑删除 + 状态为在售
        wrapper.eq(Goods::getDelFlag, 0)
                .eq(Goods::getStatus, GoodsConstants.STATUS_ON_SALE);

        // 拼接通用过滤条件：分类、关键词、价格区间等
        appendCommonConditions(wrapper, query);
        // 拼接排序规则
        appendSort(wrapper, query.getSort());

        // MyBatis‑Plus分页查询：Page(页码,页大小)
        IPage<Goods> result = goodsMapper.selectPage(new Page<>(query.getPage(), query.getSize()), wrapper);

        return toPageResponse(result);
    }

    /**
     * 查询前台商品详情
     *
     * <p>游客和登录用户均可访问；只要商品未被逻辑删除即可查看，
     * 是否在售由前台列表负责过滤，详情页保留完整信息供收藏/订单等模块复用。</p>
     *
     * @param id 商品编号
     * @return 商品详情
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public GoodsResponse getForUser(Long id) {
        // 校验id，查询商品，不存在抛404
        Goods goods = requireGoods(id);

        // 校验：必须是在售，下架或已售出 不给看详情
        if (!Objects.equals(goods.getStatus(), GoodsConstants.STATUS_ON_SALE)) {
            throw new BusinessException(404, "商品不存在或已下架");
        }

        // mapper层SQL直接数据库+1浏览量（数据库层面更新）
        goodsMapper.incrementViewCount(id);
        // 内存对象同步+1，用于返回VO
        goods.setViewCount((goods.getViewCount() == null ? 0 : goods.getViewCount()) + 1);

        return GoodsResponse.from(goods);
    }

    /**
     * 查询当前用户可编辑的商品信息
     *
     * <p>该方法只用于编辑页面回显，不增加商品浏览次数。</p>
     *
     * <p>只有商品发布者本人可以查看编辑数据；已售出商品和管理员强制下架商品
     * 不允许进入编辑页面。</p>
     *
     * @param id 商品编号
     * @return 商品编辑回显数据
     */
    @Override
    public GoodsResponse getForEdit(Long id) {
        // 校验id，查询商品，不存在抛404
        Goods goods = requireGoods(id);

        LoginUser loginUser = UserContext.requireLogin();

        // 校验当前登录用户的类型，管理员不能编辑商品
        if (loginUser.getAccountType() != AccountType.USER) {
            throw new BusinessException(403, "仅普通用户可以编辑商品");
        }

        // 只有商品发布者本人可以进入编辑页面
        if (!Objects.equals(goods.getUserId(), loginUser.getUserId())) {
            throw new BusinessException(403, "无权编辑该商品");
        }

        // 已售出商品不允许修改
        if (Objects.equals(goods.getStatus(), GoodsConstants.STATUS_SOLD)) {
            throw new BusinessException(400, "已售出商品不能编辑");
        }

        // 管理员强制下架的商品不允许用户编辑
        if (Objects.equals(goods.getOffShelfSource(), GoodsConstants.OFF_SHELF_SOURCE_ADMIN)) {
            throw new BusinessException(400, "管理员下架商品不能编辑");
        }

        // 注意：这里不能调用 incrementViewCount()
        return GoodsResponse.from(goods);
    }

    /**
     * 查询当前登录用户发布的商品
     *
     * <p>强制把查询条件中的 userId 覆盖为当前登录用户，防止通过请求参数越权查看他人商品。</p>
     *
     * @param request 商品查询条件
     * @return 商品分页数据
     */
    @Override
    public PageResponse<GoodsResponse> pageForOwner(GoodsQueryRequest request) {
        // 从登录上下文拿当前登录用户id
        Long userId = UserContext.getCurrentUserId();
        GoodsQueryRequest query = request == null ? new GoodsQueryRequest() : request;

        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        // 条件：未删除，并且商品属于当前登录用户
        wrapper.eq(Goods::getDelFlag, 0)
                .eq(Goods::getUserId, userId);

        appendCommonConditions(wrapper, query);

        // 状态筛选（我的发布页签：全部/在售/已售出/已下架）
        if (query.getStatus() != null) {
            wrapper.eq(Goods::getStatus, query.getStatus());
        }

        appendSort(wrapper, query.getSort());

        IPage<Goods> result = goodsMapper.selectPage(new Page<>(query.getPage(), query.getSize()), wrapper);

        return toPageResponse(result);
    }

    /**
     * 发布商品
     * 发布者为当前登录用户；商品默认状态：在售、无下架来源、浏览/想要数 0。
     *
     * @param request 商品保存参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(GoodsSaveRequest request) {
        // 校验入参：价格>0，图片1‑9张等
        validateSaveRequest(request);
        // 校验分类存在且启用
        requireAvailableType(request.getTypeId());

        // 获取发布人
        Long userId = UserContext.getCurrentUserId();

        Goods goods = new Goods();
        goods.setUserId(userId);
        goods.setTypeId(request.getTypeId());
        goods.setTitle(request.getTitle().trim()); // 标题去除首尾空格
        goods.setDescription(trimToNull(request.getDescription())); // 空字符串转为null入库
        goods.setPrice(request.getPrice());
        goods.setOriginalPrice(request.getOriginalPrice());
        goods.setImages(request.getImages());
        goods.setConditionLevel(request.getConditionLevel());
        goods.setStatus(GoodsConstants.STATUS_ON_SALE); // 默认发布即上架
        goods.setOffShelfSource(GoodsConstants.OFF_SHELF_SOURCE_NONE); // 无下架来源
        goods.setDelFlag(0); // 未删除
        goods.setViewCount(0); // 浏览数初始0
        goods.setWantCount(0); // 想要数初始0
        goods.setProvince(trimToNull(request.getProvince()));
        goods.setCity(trimToNull(request.getCity()));
        goods.setDistrict(trimToNull(request.getDistrict()));

        // insert返回受影响行数，不等于1 说明插入失败抛异常，事务回滚
        if (goodsMapper.insert(goods) != 1) {
            throw new BusinessException(500, "商品发布失败");
        }
    }

    /**
     * 修改商品
     * 仅发布者可修改；已售出(status=1)商品禁止修改，避免交易数据变动。
     *
     * @param id 商品编号
     * @param request 商品保存参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, GoodsSaveRequest request) {
        // 查询商品校验存在
        Goods goods = requireGoods(id);
        Long userId = UserContext.getCurrentUserId();

        // 校验：只能修改自己的商品
        checkOwner(goods, userId);

        // 业务规则：已售出商品禁止修改
        if (Objects.equals(goods.getStatus(), GoodsConstants.STATUS_SOLD)) {
            throw new BusinessException(400, "已售出商品不能修改");
        }

        // 管理员强制下架的商品，用户无权修改
        if (Objects.equals(goods.getOffShelfSource(), GoodsConstants.OFF_SHELF_SOURCE_ADMIN)) {
            throw new BusinessException(400, "管理员下架商品不能修改");
        }

        // 参数校验
        validateSaveRequest(request);
        // 校验分类
        requireAvailableType(request.getTypeId());

        // 覆盖更新字段
        goods.setTypeId(request.getTypeId());
        goods.setTitle(request.getTitle().trim());
        goods.setDescription(request.getDescription());
        goods.setPrice(request.getPrice());
        goods.setOriginalPrice(request.getOriginalPrice());
        goods.setImages(request.getImages());
        goods.setConditionLevel(request.getConditionLevel());
        goods.setProvince(trimToNull(request.getProvince()));
        goods.setCity(trimToNull(request.getCity()));
        goods.setDistrict(trimToNull(request.getDistrict()));

        if (goodsMapper.updateById(goods) != 1) {
            throw new BusinessException(500, "商品修改失败");
        }
    }

    /**
     * 修改用户商品的上下架状态
     * 规则：
     * 只允许在 0在售 与 2已下架 之间切换，不允许手动设置 1已售出；
     * 已售出商品禁止任何上下架操作；
     * 下架时下架来源记为"用户下架"；重新上架时来源归零；
     * 被管理员强制下架(offShelfSource=2)的商品，用户不能自行重新上架。
     *
     * @param id 商品编号
     * @param request 商品状态参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, GoodsStatusRequest request) {
        Goods goods = requireGoods(id);
        Long userId = UserContext.getCurrentUserId();
        // 只能操作自己的商品
        checkOwner(goods, userId);

        if (request == null || request.getStatus() == null) {
            throw new BusinessException(400, "商品状态不能为空");
        }

        Integer targetStatus = request.getStatus();
        // 用户只能选择【上架】或者【用户下架】，不能设置已售出等其他状态
        if (!Objects.equals(targetStatus, GoodsConstants.STATUS_ON_SALE)
                && !Objects.equals(targetStatus, GoodsConstants.STATUS_OFF_SHELF)) {
            throw new BusinessException(400, "用户只能上架或下架商品");
        }

        if (Objects.equals(goods.getStatus(), GoodsConstants.STATUS_SOLD)) {
            throw new BusinessException(400, "已售出商品不能修改状态");
        }

        // 管理员下架商品，用户不能恢复上架
        if (Objects.equals(goods.getOffShelfSource(), GoodsConstants.OFF_SHELF_SOURCE_ADMIN)) {
            throw new BusinessException(400, "管理员下架商品不能恢复");
        }

        // 设置下架来源：判断为true=上架=NONE；判断为false=下架=USER用户下架
        Integer source = Objects.equals(targetStatus, GoodsConstants.STATUS_ON_SALE)
                ? GoodsConstants.OFF_SHELF_SOURCE_NONE
                : GoodsConstants.OFF_SHELF_SOURCE_USER;

        // LambdaUpdateWrapper：不加载实体对象，直接构造update sql，避免乐观锁/脏数据
        LambdaUpdateWrapper<Goods> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Goods::getId, id)
                .eq(Goods::getUserId, userId)
                .eq(Goods::getDelFlag, 0)
                .set(Goods::getStatus, targetStatus)
                .set(Goods::getOffShelfSource, source);

        if (goodsMapper.update(null, wrapper) != 1) {
            throw new BusinessException(500, "商品状态修改失败");
        }
    }

    /**
     * 逻辑删除商品
     * 仅发布者可删除，且仅 0在售 / 2已下架 状态可删；已售出商品禁止删除。
     * 因实体配置了 {@code @TableLogic}，deleteById 会自动转为
     * {@code UPDATE goods SET del_flag=1 WHERE id=? AND del_flag=0}。
     *
     * @param id 商品编号
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Goods goods = requireGoods(id);
        Long userId = UserContext.getCurrentUserId();
        checkOwner(goods, userId);

        // 业务限制：已售出、管理员下架商品，用户不能删除
        if (Objects.equals(goods.getStatus(), GoodsConstants.STATUS_SOLD)) {
            throw new BusinessException(400, "已售出商品不能删除");
        }
        if (Objects.equals(goods.getOffShelfSource(), GoodsConstants.OFF_SHELF_SOURCE_ADMIN)) {
            throw new BusinessException(400, "管理员下架商品不能删除");
        }

        LambdaUpdateWrapper<Goods> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Goods::getId, id)
                .eq(Goods::getUserId, userId)
                .eq(Goods::getDelFlag, 0)
                .set(Goods::getDelFlag, 1);

        if (goodsMapper.update(null, wrapper) != 1) {
            throw new BusinessException(500, "商品删除失败");
        }
    }

    /**
     * 管理员分页查询商品
     *
     * <p>后台查看所有商品（含已下架/已售出），支持按
     * 状态、下架来源、发布者、分类、关键词、价格区间等条件筛选。</p>
     *
     * @param request 商品查询条件
     * @return 商品分页数据
     */
    @Override
    public PageResponse<GoodsResponse> pageForAdmin(GoodsQueryRequest request) {
        GoodsQueryRequest query = request == null ? new GoodsQueryRequest() : request;

        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getDelFlag, 0);

        appendCommonConditions(wrapper, query);

        // 管理员额外支持按状态、下架来源筛选
        if (query.getStatus() != null) {
            wrapper.eq(Goods::getStatus, query.getStatus());
        }
        if (query.getOffShelfSource() != null) {
            wrapper.eq(Goods::getOffShelfSource, query.getOffShelfSource());
        }

        appendSort(wrapper, query.getSort());

        IPage<Goods> result = goodsMapper.selectPage(new Page<>(query.getPage(), query.getSize()), wrapper);

        return toPageResponse(result);
    }

    /**
     * 管理员强制下架商品
     * 规则：
     * 已售出(status=1)商品不能下架；
     * 已是"管理员下架"状态时幂等返回成功；
     * 下架成功后状态置为 2，下架来源置为 2（管理员下架），用户不能再自行上架。
     *
     * @param id 商品编号
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void offShelfByAdmin(Long id) {
        Goods goods = requireGoods(id);

        // 已售出商品不能下架
        if (Objects.equals(goods.getStatus(), GoodsConstants.STATUS_SOLD)) {
            throw new BusinessException(400, "已售出商品不能下架");
        }
        // 如果已经是管理员下架，直接return，不报错（幂等）
        if (Objects.equals(goods.getStatus(), GoodsConstants.STATUS_OFF_SHELF)
                && Objects.equals(goods.getOffShelfSource(), GoodsConstants.OFF_SHELF_SOURCE_ADMIN)) {
            return;
        }

        LambdaUpdateWrapper<Goods> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Goods::getId, id)
                .eq(Goods::getDelFlag, 0)
                .in(Goods::getStatus, GoodsConstants.STATUS_ON_SALE, GoodsConstants.STATUS_OFF_SHELF) // 只允许在售/用户下架执行操作
                .set(Goods::getStatus, GoodsConstants.STATUS_OFF_SHELF)
                .set(Goods::getOffShelfSource, GoodsConstants.OFF_SHELF_SOURCE_ADMIN); // 标记管理员下架

        if (goodsMapper.update(null, wrapper) != 1) {
            throw new BusinessException(500, "商品下架失败");
        }
    }

    /**
     * 添加通用商品查询条件
     *
     * @param wrapper 商品查询条件构造器
     * @param request 商品查询请求
     */
    private void appendCommonConditions(LambdaQueryWrapper<Goods> wrapper, GoodsQueryRequest request) {
        // 分类筛选
        if (request.getTypeId() != null) {
            wrapper.eq(Goods::getTypeId, request.getTypeId());
        }

        // 指定发布人
        if (request.getUserId() != null) {
            wrapper.eq(Goods::getUserId, request.getUserId());
        }

        // 标题模糊搜索
        if (StringUtils.hasText(request.getKeyword())) {
            wrapper.like(Goods::getTitle, request.getKeyword());
        }

        // 价格大于等于最小值
        if (request.getPriceMin() != null) {
            wrapper.ge(Goods::getPrice, request.getPriceMin());
        }

        // 价格小于等于最大值
        if (request.getPriceMax() != null) {
            wrapper.le(Goods::getPrice, request.getPriceMax());
        }

        //成色筛选
        if (request.getConditionLevel() != null) {
            wrapper.eq(Goods::getConditionLevel, request.getConditionLevel());
        }

        // 参数校验：最小价格不能大于最大价格
        // a.compareTo(b) > 0 表示：a > b
        // BigDecimal 比较大小必须用compareTo()，不能用> < ==
        if (request.getPriceMin() != null && request.getPriceMax() != null &&
            request.getPriceMin().compareTo(request.getPriceMax()) > 0){
            throw new BusinessException(400, "最低价格不能高于最高价格");
        }
    }

    /**
     * 添加商品排序条件
     *
     * @param wrapper 商品查询条件构造器
     * @param sort 排序方式
     */
    private void appendSort(LambdaQueryWrapper<Goods> wrapper, String sort) {
        // 按价格升序排序
        if ("priceAsc".equals(sort)) {
            wrapper.orderByAsc(Goods::getPrice)
                    .orderByDesc(Goods::getId);
            return;
        }

        // 按价格降序排序
        if ("priceDesc".equals(sort)) {
            wrapper.orderByDesc(Goods::getPrice)
                    .orderByDesc(Goods::getId);
            return;
        }

        // 非法sort参数抛出异常；newest是默认：最新发布
        if (sort != null && !"newest".equals(sort)) {
            throw new BusinessException(400, "商品排序参数错误");
        }

        // newest：按创建时间倒序，id倒序兜底
        wrapper.orderByDesc(Goods::getCreateTime)
                .orderByDesc(Goods::getId);
    }

    /**
     * 查询商品并校验商品是否存在
     *
     * @param id 商品编号
     * @return 商品实体
     */
    private Goods requireGoods(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException(400, "商品编号参数错误");
        }

        Goods goods = goodsMapper.selectById(id);
        // 记录不存在，或者逻辑删除，抛出404
        if (goods == null || Objects.equals(goods.getDelFlag(), 1)) {
            throw new BusinessException(404, "商品不存在");
        }

        return goods;
    }

    /**
     * 校验当前用户是否为商品发布者
     *
     * @param goods 商品实体
     * @param userId 当前用户编号
     */
    private void checkOwner(Goods goods, Long userId) {
        if (!Objects.equals(goods.getUserId(), userId)) {
            throw new BusinessException(403, "无权操作该商品");
        }
    }

    /**
     * 查询可用商品分类
     *
     * @param typeId 分类编号
     */
    private void requireAvailableType(Long typeId) {
        // 校验typeId参数合法性
        if (typeId == null || typeId < 0) {
            throw new BusinessException(400, "商品分类参数错误");
        }

        // 构建查询条件
        LambdaQueryWrapper<Type> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Type::getId, typeId)      // 分类id等于传入的typeId
                .eq(Type::getDelFlag, 0) // 分类没有被逻辑删除
                .eq(Type::getStatus, 0); // 分类状态正常（启用，未隐藏）

        // 执行查询，判断分类是否存在且可用
        if (typeMapper.selectOne(wrapper) == null) {
            throw new BusinessException(400, "商品分类不存在或已隐藏");
        }
    }

    /**
     * 校验商品保存参数
     *
     * @param request 商品保存请求
     */
    private void validateSaveRequest(GoodsSaveRequest request) {
        if (request == null) {
            throw new BusinessException(400, "商品参数不能为空");
        }

        // 价格必须大于0
        // BigDecimal.signum() 返回：1 正数，0 等于 0，‑1 负数
        if (request.getPrice() == null || request.getPrice().signum() <= 0) {
            throw new BusinessException(400, "商品价格必须大于0");
        }

        // 原价不能为负数
        // BigDecimal.signum() 返回：1 正数，0 等于 0，‑1 负数
        if (request.getOriginalPrice() != null && request.getOriginalPrice().signum() < 0) {
            throw new BusinessException(400, "商品原价不能小于0");
        }

        // 图片1‑9张
        if (request.getImages() == null || request.getImages().isEmpty() ||
            request.getImages().size() > 9) {
            throw new BusinessException(400, "商品图片数量必须为1到9张");
        }

    }

    /**
     * 将分页实体转换为分页响应对象
     *
     * @param result MyBatis-Plus分页结果
     * @return 商品分页响应
     */
    private PageResponse<GoodsResponse> toPageResponse(IPage<Goods> result) {
        List<GoodsResponse> records = result.getRecords()
                .stream()
                .map(GoodsResponse::from)
                .toList();

        return PageResponse.of(
                records,
                result.getTotal(),
                result.getCurrent(),
                result.getSize()
        );
    }

    /**
     * 将空白字符串转换为null
     *
     * @param value 原始字符串
     * @return 清理后的字符串
     */
    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
