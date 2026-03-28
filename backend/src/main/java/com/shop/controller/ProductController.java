package com.shop.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.common.Result;
import com.shop.entity.Product;
import com.shop.service.ProductService;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;

/**
 * 商品控制器
 * 处理商品的增删改查接口
 */
@RestController
@RequestMapping("/api/product")
public class ProductController {
    private final ProductService productService;
    
    public ProductController(ProductService productService) {
        this.productService = productService;
    }
    
    /**
     * 分页查询商品列表（用户端）
     */
    @GetMapping("/list")
    public Result<Page<Product>> list(@RequestParam(defaultValue = "1") int page,
                                      @RequestParam(defaultValue = "10") int size,
                                      @RequestParam(required = false) Long categoryId,
                                      @RequestParam(required = false) String keyword,
                                      @RequestParam(required = false) Long merchantId) {
        return Result.success(productService.list(page, size, categoryId, keyword, merchantId));
    }
    
    /**
     * 查询商家的商品列表（商家端）
     */
    @GetMapping("/merchant/{merchantId}")
    public Result<Page<Product>> listByMerchant(@PathVariable Long merchantId,
                                                @RequestParam(defaultValue = "1") int page,
                                                @RequestParam(defaultValue = "10") int size) {
        return Result.success(productService.listByMerchant(page, size, merchantId));
    }
    
    /**
     * 获取商品详情
     */
    @GetMapping("/{id}")
    public Result<Product> getById(@PathVariable Long id) {
        Product product = productService.getById(id);
        if (product != null) {
            return Result.success(product);
        }
        return Result.error("商品不存在");
    }
    
    /**
     * 添加或更新商品
     */
    @PostMapping
    public Result<Void> add(@Valid @RequestBody Product product) {
        if (product.getId() != null) {
            if (productService.update(product)) {
                return Result.success();
            }
            return Result.error("更新商品失败");
        }
        if (productService.add(product)) {
            return Result.success();
        }
        return Result.error("添加商品失败");
    }
    
    /**
     * 更新商品
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody Product product) {
        product.setId(id);
        if (productService.update(product)) {
            return Result.success();
        }
        return Result.error("更新商品失败");
    }
    
    /**
     * 删除商品
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        if (productService.delete(id)) {
            return Result.success();
        }
        return Result.error("删除商品失败");
    }
}
