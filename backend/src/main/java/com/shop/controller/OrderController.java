package com.shop.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.common.Result;
import com.shop.entity.Order;
import com.shop.service.OrderService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
public class OrderController {
    private final OrderService orderService;
    
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }
    
    @PostMapping
    @SuppressWarnings("unchecked")
    public Result<Order> create(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());
        List<Long> productIds = ((List<Number>) params.get("productIds")).stream()
            .map(Number::longValue).collect(java.util.stream.Collectors.toList());
        List<Integer> quantities = ((List<Number>) params.get("quantities")).stream()
            .map(Number::intValue).collect(java.util.stream.Collectors.toList());
        String address = (String) params.get("address");
        Order order = orderService.createOrder(userId, productIds, quantities, address);
        return Result.success(order);
    }
    
    @PostMapping("/cart")
    @SuppressWarnings("unchecked")
    public Result<Order> createFromCart(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());
        List<Long> cartIds = ((List<Number>) params.get("cartIds")).stream()
            .map(Number::longValue).collect(java.util.stream.Collectors.toList());
        String address = (String) params.get("address");
        Order order = orderService.createFromCart(userId, cartIds, address);
        return Result.success(order);
    }
    
    @GetMapping("/user/{userId}")
    public Result<Page<Order>> listByUser(@PathVariable Long userId,
                                          @RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "10") int size) {
        return Result.success(orderService.listByUser(page, size, userId));
    }
    
    @GetMapping("/merchant/{merchantId}")
    public Result<Page<Order>> listByMerchant(@PathVariable Long merchantId,
                                              @RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "10") int size) {
        return Result.success(orderService.listByMerchant(page, size, merchantId));
    }
    
    @PutMapping("/{id}/remark")
    public Result<Void> setRemark(@PathVariable Long id, @RequestBody Map<String, String> params) {
        if (orderService.setRemark(id, params.get("remark"))) {
            return Result.success();
        }
        return Result.error("设置备注失败");
    }
    
    @PutMapping("/{id}/ship")
    public Result<Void> ship(@PathVariable Long id) {
        if (orderService.ship(id)) {
            return Result.success();
        }
        return Result.error("发货失败");
    }
    
    @PutMapping("/{id}/pay")
    public Result<Void> pay(@PathVariable Long id) {
        if (orderService.pay(id)) {
            return Result.success();
        }
        return Result.error("支付失败");
    }
    
    @PutMapping("/{id}/confirm")
    public Result<Void> confirm(@PathVariable Long id) {
        if (orderService.confirm(id)) {
            return Result.success();
        }
        return Result.error("确认收货失败");
    }
}
