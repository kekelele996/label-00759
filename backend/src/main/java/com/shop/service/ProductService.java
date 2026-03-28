package com.shop.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.entity.Category;
import com.shop.entity.Product;
import com.shop.entity.User;
import com.shop.mapper.CategoryMapper;
import com.shop.mapper.ProductMapper;
import com.shop.mapper.UserMapper;
import org.springframework.stereotype.Service;
import cn.hutool.core.util.StrUtil;

/**
 * 商品服务类
 * 处理商品的增删改查、分页查询等业务逻辑
 */
@Service
public class ProductService {
    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;
    private final UserMapper userMapper;
    
    public ProductService(ProductMapper productMapper, CategoryMapper categoryMapper, UserMapper userMapper) {
        this.productMapper = productMapper;
        this.categoryMapper = categoryMapper;
        this.userMapper = userMapper;
    }
    
    /**
     * 分页查询商品列表（用户端）
     * 只返回上架状态的商品，支持按分类、关键词、商家筛选
     * @param page 页码
     * @param size 每页数量
     * @param categoryId 分类ID（可选）
     * @param keyword 搜索关键词（可选）
     * @param merchantId 商家ID（可选）
     * @return 商品分页数据
     */
    public Page<Product> list(int page, int size, Long categoryId, String keyword, Long merchantId) {
        Page<Product> p = new Page<>(page, size);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        
        // 只查询上架商品
        wrapper.eq(Product::getStatus, 1);
        
        // 按分类筛选
        if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }
        
        // 按关键词模糊搜索
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like(Product::getName, keyword);
        }
        
        // 按商家筛选
        if (merchantId != null) {
            wrapper.eq(Product::getMerchantId, merchantId);
        }
        
        wrapper.orderByDesc(Product::getCreateTime);
        Page<Product> result = productMapper.selectPage(p, wrapper);
        
        // 填充分类名称和商家名称
        result.getRecords().forEach(this::fillProductInfo);
        return result;
    }
    
    /**
     * 分页查询商家的商品列表（商家端）
     * 返回该商家的所有商品，包括下架的
     * @param page 页码
     * @param size 每页数量
     * @param merchantId 商家ID
     * @return 商品分页数据
     */
    public Page<Product> listByMerchant(int page, int size, Long merchantId) {
        Page<Product> p = new Page<>(page, size);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getMerchantId, merchantId).orderByDesc(Product::getCreateTime);
        Page<Product> result = productMapper.selectPage(p, wrapper);
        result.getRecords().forEach(this::fillProductInfo);
        return result;
    }
    
    /**
     * 添加商品
     * @param product 商品信息
     * @return 添加成功返回true
     */
    public boolean add(Product product) {
        product.setStatus(1); // 默认上架
        product.setDeleted(0);
        return productMapper.insert(product) > 0;
    }
    
    /**
     * 更新商品信息
     * @param product 商品信息
     * @return 更新成功返回true
     */
    public boolean update(Product product) {
        return productMapper.updateById(product) > 0;
    }
    
    /**
     * 删除商品（逻辑删除）
     * @param id 商品ID
     * @return 删除成功返回true
     */
    public boolean delete(Long id) {
        return productMapper.deleteById(id) > 0;
    }
    
    /**
     * 根据ID获取商品详情
     * @param id 商品ID
     * @return 商品信息（包含分类名称和商家名称）
     */
    public Product getById(Long id) {
        Product product = productMapper.selectById(id);
        if (product != null) {
            fillProductInfo(product);
        }
        return product;
    }
    
    /**
     * 填充商品的分类名称和商家名称
     * @param product 商品对象
     */
    private void fillProductInfo(Product product) {
        Category category = categoryMapper.selectById(product.getCategoryId());
        if (category != null) {
            product.setCategoryName(category.getName());
        }
        User merchant = userMapper.selectById(product.getMerchantId());
        if (merchant != null) {
            product.setMerchantName(merchant.getNickname());
        }
    }
}
