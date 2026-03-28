package com.shop.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shop.entity.Product;
import com.shop.entity.Review;
import com.shop.entity.User;
import com.shop.mapper.ProductMapper;
import com.shop.mapper.ReviewMapper;
import com.shop.mapper.UserMapper;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ReviewService {
    private final ReviewMapper reviewMapper;
    private final UserMapper userMapper;
    private final ProductMapper productMapper;
    
    public ReviewService(ReviewMapper reviewMapper, UserMapper userMapper, ProductMapper productMapper) {
        this.reviewMapper = reviewMapper;
        this.userMapper = userMapper;
        this.productMapper = productMapper;
    }
    
    public List<Review> listByProduct(Long productId) {
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getProductId, productId).orderByDesc(Review::getCreateTime);
        List<Review> reviews = reviewMapper.selectList(wrapper);
        reviews.forEach(this::fillInfo);
        return reviews;
    }
    
    public boolean add(Review review) {
        return reviewMapper.insert(review) > 0;
    }
    
    private void fillInfo(Review review) {
        User user = userMapper.selectById(review.getUserId());
        if (user != null) review.setUserName(user.getNickname());
        Product product = productMapper.selectById(review.getProductId());
        if (product != null) review.setProductName(product.getName());
    }
}
