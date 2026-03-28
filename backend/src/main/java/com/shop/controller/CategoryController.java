package com.shop.controller;

import com.shop.common.Result;
import com.shop.entity.Category;
import com.shop.service.CategoryService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/category")
public class CategoryController {
    private final CategoryService categoryService;
    
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }
    
    @GetMapping("/list")
    public Result<List<Category>> list() {
        return Result.success(categoryService.list());
    }
    
    @PostMapping
    public Result<Void> add(@RequestBody Category category) {
        if (categoryService.add(category)) {
            return Result.success();
        }
        return Result.error("添加分类失败");
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        if (categoryService.delete(id)) {
            return Result.success();
        }
        return Result.error("删除分类失败");
    }
    
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Category category) {
        category.setId(id);
        if (categoryService.updateById(category)) {
            return Result.success();
        }
        return Result.error("更新分类失败");
    }
}
