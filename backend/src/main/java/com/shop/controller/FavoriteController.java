package com.shop.controller;

import com.shop.common.Result;
import com.shop.entity.Favorite;
import com.shop.service.FavoriteService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/favorite")
public class FavoriteController {
    private final FavoriteService favoriteService;
    
    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }
    
    @GetMapping("/user/{userId}")
    public Result<List<Favorite>> list(@PathVariable Long userId) {
        return Result.success(favoriteService.list(userId));
    }
    
    @PostMapping
    public Result<Void> add(@RequestBody Map<String, Long> params) {
        if (favoriteService.add(params.get("userId"), params.get("productId"))) {
            return Result.success();
        }
        return Result.error("收藏失败");
    }
    
    @DeleteMapping
    public Result<Void> delete(@RequestParam Long userId, @RequestParam Long productId) {
        if (favoriteService.delete(userId, productId)) {
            return Result.success();
        }
        return Result.error("取消收藏失败");
    }
    
    @GetMapping("/check")
    public Result<Boolean> check(@RequestParam Long userId, @RequestParam Long productId) {
        return Result.success(favoriteService.isFavorite(userId, productId));
    }
}
