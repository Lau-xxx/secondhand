package com.example.secondhand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.secondhand.common.BusinessException;
import com.example.secondhand.constant.GoodsConstants;
import com.example.secondhand.constant.OrderConstants;
import com.example.secondhand.dto.OrderAddressSnapshot;
import com.example.secondhand.dto.request.OrderCreateRequest;
import com.example.secondhand.dto.request.OrderQueryRequest;
import com.example.secondhand.dto.response.OrderResponse;
import com.example.secondhand.dto.response.PageResponse;
import com.example.secondhand.entity.Address;
import com.example.secondhand.entity.Goods;
import com.example.secondhand.entity.Orders;
import com.example.secondhand.mapper.AddressMapper;
import com.example.secondhand.mapper.GoodsMapper;
import com.example.secondhand.mapper.OrdersMapper;
import com.example.secondhand.security.UserContext;
import com.example.secondhand.service.OrdersService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
/**
 * 订单业务实现类
 *
 * <p>创建订单时会在同一个事务中完成：
 * 商品校验、地址校验、商品售出、订单插入。</p>
 */
@Service
public class OrdersServiceImpl extends ServiceImpl<OrdersMapper, Orders> implements OrdersService {

    @Autowired
    private OrdersMapper ordersMapper;

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private AddressMapper addressMapper;

    @Autowired
    private ObjectMapper objectMapper; // JSON 序列化工具

    /**
     * 创建订单
     *
     * <p>商品会在订单创建成功前立即改为已售出，
     * 从而防止同一个商品被多个用户同时下单。</p>
     *
     * @param request 创建订单请求参数
     * @return 创建成功后的订单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderResponse create(OrderCreateRequest request) {
        // 校验前端传的参数是否合法
        validateCreateRequest(request);

        // 从登录 token 里拿到当前登录买家 ID
        Long buyerId = UserContext.getCurrentUserId();

        // 根据商品 id 去 goods 表查询商品信息
        Goods goods = goodsMapper.selectById(request.getGoodsId());
        // 校验商品能不能下单：商品是否存在、是否在售、不能买自己的商品、价格合法。不满足抛异常
        validateGoodsForOrder(goods, buyerId);

        // 根据地址 id 查询收货地址
        Address address = addressMapper.selectById(request.getAddressId());
        // 校验收货地址：地址存在，并且这个地址是当前登录买家的，不能拿别人地址下单
        validateAddressForOrder(address, buyerId);

        // 生成地址快照对象
        OrderAddressSnapshot addressSnapshot = OrderAddressSnapshot.from(address);
        // 把快照对象序列化成 JSON 字符串，存到订单表 `address_snapshot` 字段
        String addressSnapshotJson = serializeAddressSnapshot(addressSnapshot);
        if (addressSnapshotJson.length() > OrderConstants.ADDRESS_SNAPSHOT_MAX_LENGTH) {
            throw new BusinessException(400, "收货地址内容过长，无法保存订单快照");
        }

        int soldRows = goodsMapper.markSoldIfOnSale(goods.getId());
        if (soldRows != 1) {
            throw new BusinessException(400, "商品已售出、已下架或不存在");
        }

        Orders order = new Orders();
        order.setOrderNo(generateOrderNo());
        order.setGoodsId(goods.getId());
        order.setGoodsTitle(goods.getTitle());
        order.setGoodsImage(getMainImage(goods));
        order.setBuyerId(buyerId);
        order.setSellerId(goods.getUserId());
        order.setAddressId(address.getId());
        order.setAddressSnapshot(addressSnapshotJson);
        order.setPrice(goods.getPrice());
        order.setStatus(OrderConstants.STATUS_PENDING_PAYMENT);
        order.setRemark(trimToNull(request.getRemark()));

        if (ordersMapper.insert(order) != 1) {
            throw new BusinessException(500, "订单创建失败");
        }

        // 重新查询刚保存的订单，确认入库成功
        Orders savedOrder = ordersMapper.selectById(order.getId());
        if (savedOrder == null) {
            throw new BusinessException(500, "订单查询失败");
        }

        // 把数据库订单实体，转为给前端返回的 OrderResponse 对象，返回给前端
        return OrderResponse.from(savedOrder, addressSnapshot);
    }

    /**
     * 分页查询当前用户购买的订单
     *
     * @param request 分页查询参数
     * @return 买家订单分页数据
     */
    @Override
    public PageResponse<OrderResponse> pageForBuyer(OrderQueryRequest request) {
        Long buyerId = UserContext.getCurrentUserId();
        return pageByOwner(request, buyerId, true);
    }

    /**
     * 分页查询当前用户出售的订单
     *
     * @param request 分页查询参数
     * @return 卖家订单分页数据
     */
    @Override
    public PageResponse<OrderResponse> pageForSeller(OrderQueryRequest request) {
        Long sellerId = UserContext.getCurrentUserId();
        return pageByOwner(request, sellerId, false);
    }

    /**
     * 查询订单详情
     *
     * @param id 订单主键
     * @return 订单详情
     */
    @Override
    public OrderResponse getDetail(Long id) {
        // 校验订单 id 参数合法性
        if (id == null || id <= 0) {
            throw new BusinessException(400, "订单编号错误");
        }

        Orders order = ordersMapper.selectById(id);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }

        Long userId = UserContext.getCurrentUserId();
        // 校验权限：当前登录人必须是订单买家 or 卖家，其他人不能看这个订单
        checkOrderOwner(order, userId);
        return toResponse(order);
    }

    /**
     * 模拟支付订单
     *
     * <p>支付不接收前端金额，避免客户端篡改成交价；订单状态条件同时放在
     * UPDATE 中，防止重复支付或并发请求重复推进状态。</p>
     *
     * @param id 订单主键
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pay(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException(400, "订单编号错误");
        }
        Long buyerId = UserContext.getCurrentUserId();

        Orders order = ordersMapper.selectById(id);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        // 权限校验：只有订单买家才能支付，卖家不能支付
        if (!Objects.equals(order.getBuyerId(), buyerId)) {
            throw new BusinessException(403, "只有买家可以支付订单");
        }
        // 状态校验：只有【待付款】才能支付；
        if (!Objects.equals(order.getStatus(), OrderConstants.STATUS_PENDING_PAYMENT)) {
            throw new BusinessException(400, "只有待付款订单可以支付");
        }
        if (order.getPrice() == null || order.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(400, "订单金额错误");
        }

        LocalDateTime payTime = LocalDateTime.now();
        LambdaUpdateWrapper<Orders> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Orders::getId, id)
                .eq(Orders::getBuyerId, buyerId)
                .eq(Orders::getStatus, OrderConstants.STATUS_PENDING_PAYMENT)
                .set(Orders::getStatus, OrderConstants.STATUS_PENDING_SHIPMENT)
                .set(Orders::getPayTime, payTime);

        if (ordersMapper.update(null, wrapper) != 1) {
            throw new BusinessException(400, "订单已支付或状态已变更");
        }
    }

    /**
     * 取消待付款订单
     *
     * <p>取消订单时会同时把商品恢复为在售状态。</p>
     *
     * @param id 订单主键
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long id) {
        // 校验订单 id 参数合法性
        if (id == null || id <= 0) {
            throw new BusinessException(400, "订单编号错误");
        }

        Long buyerId = UserContext.getCurrentUserId();

        Orders order = ordersMapper.selectById(id);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        // 权限校验：只有订单买家才能取消，卖家不能取消
        if (!Objects.equals(order.getBuyerId(), buyerId)) {
            throw new BusinessException(403, "只有买家可以取消订单");
        }
        // 状态校验：只有【待付款】才能取消；已付款、已取消订单不能再取消
        if (!Objects.equals(order.getStatus(), OrderConstants.STATUS_PENDING_PAYMENT)) {
            throw new BusinessException(400, "只有待付款订单可以取消");
        }

        LocalDateTime cancelTime = LocalDateTime.now();
        LambdaUpdateWrapper<Orders> wrapper = new LambdaUpdateWrapper<>();
        /*
        * 必须同时满足：订单 id 匹配、买家 id 匹配、订单状态 = 待付款
        * 更新：订单状态改为【已取消】，填充取消时间。
        * 多条件 eq 防止并发问题：防止已经不是待付款订单还被取消
         */
        wrapper.eq(Orders::getId, id)
                .eq(Orders::getBuyerId, buyerId)
                .eq(Orders::getStatus, OrderConstants.STATUS_PENDING_PAYMENT)
                .set(Orders::getStatus, OrderConstants.STATUS_CANCELLED)
                .set(Orders::getCancelTime, cancelTime);

        if (ordersMapper.update(null, wrapper) != 1) {
            throw new BusinessException(500, "订单取消失败");
        }

        if (goodsMapper.restoreOnSaleIfSold(order.getGoodsId()) != 1) {
            throw new BusinessException(500, "商品恢复在售失败");
        }
    }

    /**
     * 模拟卖家发货
     *
     * <p>方法会校验订单是否存在、当前用户是否为订单卖家，
     * 以及订单是否处于待发货状态。</p>
     *
     * <p>更新订单时会再次使用卖家编号和待发货状态作为条件，
     * 防止并发请求导致订单重复发货。</p>
     *
     * <p>发货成功后，订单状态从待发货变为待收货，
     * 并记录当前发货时间。</p>
     *
     * @param id 订单主键
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void ship(Long id) {
        // 校验订单 id 参数合法性
        if (id == null || id <= 0) {
            throw new BusinessException(400, "订单编号错误");
        }

        Long sellerId = UserContext.getCurrentUserId();

        Orders order = ordersMapper.selectById(id);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        // 权限校验：只有订单卖家才能发货
        if (!Objects.equals(order.getSellerId(), sellerId)) {
            throw new BusinessException(403, "只有卖家可以发货");
        }
        // 状态校验：只有【待发货】才能发货
        if (!Objects.equals(order.getStatus(), OrderConstants.STATUS_PENDING_SHIPMENT)) {
            throw new BusinessException(400, "只有待发货订单可以发货");
        }

        LocalDateTime shipTime = LocalDateTime.now();

        LambdaUpdateWrapper<Orders> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Orders::getId, id)
                .eq(Orders::getSellerId, sellerId)
                .eq(Orders::getStatus, OrderConstants.STATUS_PENDING_SHIPMENT)
                .set(Orders::getStatus, OrderConstants.STATUS_PENDING_RECEIPT)
                .set(Orders::getShipTime, shipTime);

        if (ordersMapper.update(null, wrapper) != 1) {
            throw new BusinessException(500, "订单发货失败");
        }
    }

    /**
     * 模拟买家确认收货
     *
     * <p>方法会校验订单是否存在、当前用户是否为订单买家，
     * 以及订单是否处于待收货状态。</p>
     *
     * <p>更新订单时会再次使用买家编号和待收货状态作为条件，
     * 防止并发请求导致订单重复确认收货。</p>
     *
     * <p>确认收货成功后，订单状态从待收货变为已完成，
     * 并记录当前完成时间。</p>
     *
     * @param id 订单主键
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmReceipt(Long id) {
        // 校验订单 id 参数合法性
        if (id == null || id <= 0) {
            throw new BusinessException(400, "订单编号错误");
        }

        Long buyerId = UserContext.getCurrentUserId();

        Orders order = ordersMapper.selectById(id);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        // 权限校验：只有订单买家才能确认收货
        if (!Objects.equals(order.getBuyerId(), buyerId)) {
            throw new BusinessException(403, "只有买家可以确认收货");
        }
        // 状态校验：只有【待收货】才能确认收货
        if (!Objects.equals(order.getStatus(), OrderConstants.STATUS_PENDING_RECEIPT)) {
            throw new BusinessException(400, "只有待收货订单可以确认收货");
        }

        LocalDateTime finishTime = LocalDateTime.now();

        LambdaUpdateWrapper<Orders> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Orders::getId, id)
                .eq(Orders::getBuyerId, buyerId)
                .eq(Orders::getStatus, OrderConstants.STATUS_PENDING_RECEIPT)
                .set(Orders::getStatus, OrderConstants.STATUS_COMPLETED)
                .set(Orders::getFinishTime, finishTime);

        if (ordersMapper.update(null, wrapper) != 1) {
            throw new BusinessException(500, "订单确认收货失败");
        }
    }

    /**
     * 根据买家或卖家身份分页查询订单
     *
     * @param request 查询参数
     * @param userId 当前登录用户编号
     * @param buyerQuery 是否按买家查询
     * @return 订单分页数据
     */
    private PageResponse<OrderResponse> pageByOwner(OrderQueryRequest request, Long userId, Boolean buyerQuery) {
        // 如果前端传的分页参数是 null，新建空查询对象，防止空指针
        OrderQueryRequest query = request == null ? new OrderQueryRequest() : request;

        Page<Orders> page = new Page<>(query.getPage(), query.getSize());

        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        // 买家查询就 where buyer_id = 当前用户；卖家查询 where seller_id = 当前用户
        if (buyerQuery) {
            wrapper.eq(Orders::getBuyerId, userId);
        } else {
            wrapper.eq(Orders::getSellerId, userId);
        }

        // 如果前端传了订单状态筛选（比如只查待付款），追加状态条件
        if (query.getStatus() != null) {
            wrapper.eq(Orders::getStatus, query.getStatus());
        }
        // 排序：按创建时间倒序，最新订单放前面；创建时间相同再按 id 倒序
        wrapper.orderByDesc(Orders::getCreateTime)
                .orderByDesc(Orders::getId);

        // 执行分页查询，拿到分页结果（总条数 + 当前页订单列表）
        IPage<Orders> result = ordersMapper.selectPage(page, wrapper);
        // Java Stream 流：把数据库 Orders 实体列表，循环转成前端 OrderResponse 对象列表
        List<OrderResponse> records = result.getRecords()
                .stream()
                .map(this::toResponse)
                .toList();

        return PageResponse.of(
                records,
                result.getTotal(),
                result.getCurrent(),
                result.getSize()
        );
    }

    /**
     * 序列化地址快照
     *
     * @param snapshot 地址快照对象
     * @return 地址 JSON 字符串
     */
    private String serializeAddressSnapshot(OrderAddressSnapshot snapshot) {
        try {
            return objectMapper.writeValueAsString(snapshot);
        } catch (JsonProcessingException e) {
            throw new BusinessException(500, "收货地址快照生成失败");
        }
    }

    /**
     * 将订单实体转换为响应对象
     *
     * @param order 订单实体
     * @return 订单响应对象
     */
    private OrderResponse toResponse(Orders order) {
        OrderAddressSnapshot snapshot = deserializeAddressSnapshot(order.getAddressSnapshot());
        return OrderResponse.from(order, snapshot);
    }

    /**
     * 反序列化订单地址快照
     *
     * @param json 地址快照 JSON 字符串
     * @return 地址快照对象
     */
    private OrderAddressSnapshot deserializeAddressSnapshot(String json) {
        if (!StringUtils.hasText(json)) {
            return null;
        }
        try {
            return objectMapper.readValue(json, OrderAddressSnapshot.class);
        } catch (JsonProcessingException e) {
            throw new BusinessException(500, "订单地址快照解析失败");
        }
    }

    /**
     * 校验创建订单请求
     *
     * @param request 创建订单请求参数
     */
    private void validateCreateRequest(OrderCreateRequest request) {
        if (request == null) {
            throw new BusinessException(400, "订单参数不能为空");
        }
        if (request.getGoodsId() == null || request.getGoodsId() <= 0) {
            throw new BusinessException(400, "商品编号错误");
        }
        if (request.getAddressId() == null || request.getAddressId() <= 0) {
            throw new BusinessException(400, "地址编号错误");
        }
        if (request.getRemark() != null && request.getRemark().length() > 255) {
            throw new BusinessException(400, "买家留言不能超过255个字符");
        }
    }

    /**
     * 校验商品是否可以下单
     *
     * @param goods 商品实体
     * @param buyerId 买家编号
     */
    private void validateGoodsForOrder(Goods goods, Long buyerId) {
        if (goods == null || Objects.equals(goods.getDelFlag(), 1)) {
            throw new BusinessException(400, "商品不存在");
        }

        if (!Objects.equals(goods.getStatus(), GoodsConstants.STATUS_ON_SALE)) {
            throw new BusinessException(400, "商品当前不可购买");
        }

        if (Objects.equals(goods.getUserId(), buyerId)) {
            throw new BusinessException(400, "不能购买自己发布的商品");
        }

        if (goods.getPrice() == null || goods.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(400, "商品价格错误");
        }
    }

    /**
     * 校验收货地址是否属于当前用户
     *
     * @param address 地址实体
     * @param buyerId 买家编号
     */
    private void validateAddressForOrder(Address address, Long buyerId) {
        if (address == null || Objects.equals(address.getDelFlag(), 1)) {
            throw new BusinessException(404, "收货地址不存在");
        }

        if (!Objects.equals(address.getUserId(), buyerId)) {
            throw new BusinessException(403, "无权使用该收货地址");
        }
    }

    /**
     * 检查当前用户是否可以访问订单
     *
     * @param order 订单实体
     * @param userId 当前用户编号
     */
    private void checkOrderOwner(Orders order, Long userId) {
        boolean buyer = Objects.equals(order.getBuyerId(), userId);
        boolean seller = Objects.equals(order.getSellerId(), userId);

        if (!buyer && !seller) {
            throw new BusinessException(403, "无权查看该订单");
        }
    }

    /**
     * 获取商品主图
     *
     * @param goods 商品实体
     * @return 商品主图地址
     */
    private String getMainImage(Goods goods) {
        if (goods.getImages() == null || goods.getImages().isEmpty()) {
            return null;
        }

        return goods.getImages().get(0);
    }

    /**
     * 生成不超过32位的订单号
     *
     * @return 唯一订单号
     */
    private String generateOrderNo() {
        String orderNo;

        do {
            orderNo = UUID.randomUUID().toString().replace("-", "");
        } while (orderNoExists(orderNo));
        return orderNo;
    }

    /**
     * 检查订单号是否已经存在
     *
     * @param orderNo 订单号
     * @return 已存在返回true，否则返回false
     */
    private boolean orderNoExists(String orderNo) {
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Orders::getOrderNo, orderNo);
        return ordersMapper.selectCount(wrapper) > 0;
    }

    /**
     * 清理文本参数
     *
     * @param value 原始文本
     * @return 去除首尾空格后的文本，空文本返回null
     */
    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
