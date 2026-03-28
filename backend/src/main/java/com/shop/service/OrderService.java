package com.shop.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.common.OrderStatus;
import com.shop.config.BusinessException;
import com.shop.entity.*;
import com.shop.mapper.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import cn.hutool.core.util.IdUtil;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 订单服务类
 * 处理订单创建、支付、发货、确认收货等核心业务逻辑
 */
@Service
public class OrderService {
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ProductMapper productMapper;
    private final CartMapper cartMapper;
    private final UserMapper userMapper;
    
    public OrderService(OrderMapper orderMapper, OrderItemMapper orderItemMapper, 
                       ProductMapper productMapper, CartMapper cartMapper, UserMapper userMapper) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.productMapper = productMapper;
        this.cartMapper = cartMapper;
        this.userMapper = userMapper;
    }
    
    /**
     * 创建订单
     * 支持多商品下单，会按商家拆分成多个订单
     * @param userId 用户ID
     * @param productIds 商品ID列表
     * @param quantities 对应的购买数量列表
     * @param address 收货地址
     * @return 最后创建的订单（多商家时返回最后一个）
     * @throws BusinessException 用户不存在、商品下架、库存不足时抛出
     */
    @Transactional
    public Order createOrder(Long userId, List<Long> productIds, List<Integer> quantities, String address) {
        log.info("创建订单: userId={}, products={}", userId, productIds);
        
        // 1. 校验用户状态
        User user = userMapper.selectById(userId);
        if (user == null || user.getStatus() != 1) {
            throw new BusinessException("用户不存在或已被禁用");
        }
        
        // 2. 构建商品ID与数量的映射
        Map<Long, Integer> qtyMap = new java.util.HashMap<>();
        for (int i = 0; i < productIds.size(); i++) {
            qtyMap.put(productIds.get(i), quantities.get(i));
        }
        
        // 3. 批量查询商品信息
        List<Product> products = productMapper.selectBatchIds(productIds);
        
        // 4. 校验商品状态和库存
        for (Product p : products) {
            if (p.getStatus() != 1) {
                throw new BusinessException("商品[" + p.getName() + "]已下架");
            }
            int qty = qtyMap.get(p.getId());
            if (qty <= 0) {
                throw new BusinessException("购买数量必须大于0");
            }
            if (p.getStock() < qty) {
                throw new BusinessException("商品[" + p.getName() + "]库存不足，当前库存：" + p.getStock());
            }
        }
        
        // 5. 按商家分组，每个商家生成一个订单
        Map<Long, List<Product>> merchantProducts = products.stream()
            .collect(Collectors.groupingBy(Product::getMerchantId));
        
        // 准备批量更新的商品列表
        List<Product> productsToUpdate = new ArrayList<>();
        Order lastOrder = null;
        
        for (Map.Entry<Long, List<Product>> entry : merchantProducts.entrySet()) {
            // 创建订单主记录
            Order order = new Order();
            order.setOrderNo(IdUtil.simpleUUID());
            order.setUserId(userId);
            order.setMerchantId(entry.getKey());
            order.setAddress(address);
            order.setStatus(OrderStatus.PENDING_PAYMENT.getCode());
            order.setDeleted(0);
            
            // 计算订单总金额并准备扣减库存
            BigDecimal total = BigDecimal.ZERO;
            for (Product p : entry.getValue()) {
                int qty = qtyMap.get(p.getId());
                total = total.add(p.getPrice().multiply(BigDecimal.valueOf(qty)));
                
                // 扣减库存
                p.setStock(p.getStock() - qty);
                productsToUpdate.add(p);
            }
            order.setTotalAmount(total);
            orderMapper.insert(order);
            
            // 创建订单明细
            for (Product p : entry.getValue()) {
                int qty = qtyMap.get(p.getId());
                OrderItem item = new OrderItem();
                item.setOrderId(order.getId());
                item.setProductId(p.getId());
                item.setProductName(p.getName());
                item.setPrice(p.getPrice());
                item.setQuantity(qty);
                item.setSubtotal(p.getPrice().multiply(BigDecimal.valueOf(qty)));
                orderItemMapper.insert(item);
            }
            lastOrder = order;
            log.info("订单创建成功: orderNo={}, amount={}", order.getOrderNo(), total);
        }
        
        // 批量更新库存
        if (!productsToUpdate.isEmpty()) {
            for (Product p : productsToUpdate) {
                productMapper.updateById(p);
            }
        }
        
        return lastOrder;
    }
    
    /**
     * 从购物车创建订单
     * @param userId 用户ID
     * @param cartIds 购物车项ID列表
     * @param address 收货地址
     * @return 创建的订单
     */
    @Transactional
    public Order createFromCart(Long userId, List<Long> cartIds, String address) {
        List<Cart> carts = cartMapper.selectBatchIds(cartIds);
        List<Long> productIds = carts.stream().map(Cart::getProductId).collect(Collectors.toList());
        List<Integer> quantities = carts.stream().map(Cart::getQuantity).collect(Collectors.toList());
        Order order = createOrder(userId, productIds, quantities, address);
        // 下单成功后清空购物车
        cartMapper.deleteBatchIds(cartIds);
        return order;
    }
    
    /**
     * 分页查询用户订单
     */
    public Page<Order> listByUser(int page, int size, Long userId) {
        Page<Order> p = new Page<>(page, size);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId).orderByDesc(Order::getCreateTime);
        Page<Order> result = orderMapper.selectPage(p, wrapper);
        fillOrderInfoBatch(result.getRecords());
        return result;
    }
    
    /**
     * 分页查询商家订单
     */
    public Page<Order> listByMerchant(int page, int size, Long merchantId) {
        Page<Order> p = new Page<>(page, size);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getMerchantId, merchantId).orderByDesc(Order::getCreateTime);
        Page<Order> result = orderMapper.selectPage(p, wrapper);
        fillOrderInfoBatch(result.getRecords());
        return result;
    }
    
    /**
     * 设置订单备注
     */
    public boolean setRemark(Long orderId, String remark) {
        Order order = orderMapper.selectById(orderId);
        if (order != null) {
            order.setRemark(remark);
            return orderMapper.updateById(order) > 0;
        }
        return false;
    }
    
    /**
     * 订单发货（只有待发货状态可以发货）
     */
    public boolean ship(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order != null && order.getStatus().equals(OrderStatus.PENDING_SHIPMENT.getCode())) {
            order.setStatus(OrderStatus.SHIPPED.getCode());
            order.setShipTime(LocalDateTime.now());
            log.info("订单发货: orderId={}", orderId);
            return orderMapper.updateById(order) > 0;
        }
        return false;
    }
    
    /**
     * 订单支付（只有待付款状态可以支付）
     */
    public boolean pay(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order != null && order.getStatus().equals(OrderStatus.PENDING_PAYMENT.getCode())) {
            order.setStatus(OrderStatus.PENDING_SHIPMENT.getCode());
            order.setPayTime(LocalDateTime.now());
            log.info("订单支付: orderId={}", orderId);
            return orderMapper.updateById(order) > 0;
        }
        return false;
    }
    
    /**
     * 确认收货（只有已发货状态可以确认）
     */
    public boolean confirm(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order != null && order.getStatus().equals(OrderStatus.SHIPPED.getCode())) {
            order.setStatus(OrderStatus.COMPLETED.getCode());
            log.info("订单确认收货: orderId={}", orderId);
            return orderMapper.updateById(order) > 0;
        }
        return false;
    }
    
    /**
     * 批量填充订单关联信息（订单明细、买家、商家）
     */
    private void fillOrderInfoBatch(List<Order> orders) {
        if (orders.isEmpty()) {
            return;
        }
        
        // 批量查询所有订单ID
        List<Long> orderIds = orders.stream().map(Order::getId).collect(Collectors.toList());
        
        // 批量查询订单明细
        LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.in(OrderItem::getOrderId, orderIds);
        List<OrderItem> orderItems = orderItemMapper.selectList(itemWrapper);
        
        // 按订单ID分组
        Map<Long, List<OrderItem>> itemsByOrderId = orderItems.stream()
            .collect(Collectors.groupingBy(OrderItem::getOrderId));
        
        // 批量查询用户信息
        Set<Long> userIds = new HashSet<>();
        orders.forEach(order -> {
            userIds.add(order.getUserId());
            userIds.add(order.getMerchantId());
        });
        
        List<User> users = userMapper.selectBatchIds(userIds);
        Map<Long, User> userMap = users.stream()
            .collect(Collectors.toMap(User::getId, Function.identity()));
        
        // 填充订单信息
        for (Order order : orders) {
            order.setItems(itemsByOrderId.getOrDefault(order.getId(), new ArrayList<>()));
            User buyer = userMap.get(order.getUserId());
            if (buyer != null) {
                order.setUserName(buyer.getNickname());
            }
            User merchant = userMap.get(order.getMerchantId());
            if (merchant != null) {
                order.setMerchantName(merchant.getNickname());
            }
        }
    }
    
    /**
     * 填充订单关联信息（订单明细、买家、商家）
     * @deprecated 使用 fillOrderInfoBatch 替代
     */
    @Deprecated
    private void fillOrderInfo(Order order) {
        LambdaQueryWrapper<OrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderItem::getOrderId, order.getId());
        order.setItems(orderItemMapper.selectList(wrapper));
        User user = userMapper.selectById(order.getUserId());
        if (user != null) order.setUserName(user.getNickname());
        User merchant = userMapper.selectById(order.getMerchantId());
        if (merchant != null) order.setMerchantName(merchant.getNickname());
    }
}
