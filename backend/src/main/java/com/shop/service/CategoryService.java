package com.shop.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shop.entity.Category;
import com.shop.mapper.CategoryMapper;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CategoryService {
    private final CategoryMapper categoryMapper;
    
    public CategoryService(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }
    
    public List<Category> list() {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Category::getSort);
        return categoryMapper.selectList(wrapper);
    }
    
    public boolean add(Category category) {
        category.setDeleted(0);
        return categoryMapper.insert(category) > 0;
    }
    
    public boolean delete(Long id) {
        return categoryMapper.deleteById(id) > 0;
    }
    
    public boolean updateById(Category category) {
        return categoryMapper.updateById(category) > 0;
    }
    
    public Category getById(Long id) {
        return categoryMapper.selectById(id);
    }
}
