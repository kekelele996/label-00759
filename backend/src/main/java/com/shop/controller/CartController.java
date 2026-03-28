package com.shop.controller;

import com.shop.common.Result;
import com.shop.entity.Cart;
import com.shop.service.CartService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    private final CartService cartService;
    
    public CartController(CartService cartService) {
        this.cartService = cartService;
    }
    
    @GetMapping("/user/{userId}")
    public Result<List<Cart>> list(@PathVariable Long userId) {
        return Result.success(cartService.list(userId));
    }
    
    @PostMapping
    public Result<Void> add(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());
        Long productId = Long.valueOf(params.get("productId").toString());
        Integer quantity = Integer.valueOf(params.get("quantity").toString());
        if (cartService.add(userId, productId, quantity)) {
            return Result.success();
        }
        return Result.error("添加购物车失败");
    }
    
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        if (cartService.update(id, params.get("quantity"))) {
            return Result.success();
        }
        return Result.error("更新购物车失败");
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        if (cartService.delete(id)) {
            return Result.success();
        }
        return Result.error("删除购物车失败");
    }
}
