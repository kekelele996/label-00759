package com.shop.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shop.entity.Cart;
import com.shop.entity.Product;
import com.shop.mapper.CartMapper;
import com.shop.mapper.ProductMapper;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CartService {
    private final CartMapper cartMapper;
    private final ProductMapper productMapper;
    
    public CartService(CartMapper cartMapper, ProductMapper productMapper) {
        this.cartMapper = cartMapper;
        this.productMapper = productMapper;
    }
    
    public List<Cart> list(Long userId) {
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId).orderByDesc(Cart::getCreateTime);
        List<Cart> carts = cartMapper.selectList(wrapper);
        carts.forEach(this::fillCartInfo);
        return carts;
    }
    
    public boolean add(Long userId, Long productId, Integer quantity) {
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId).eq(Cart::getProductId, productId);
        Cart existing = cartMapper.selectOne(wrapper);
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + quantity);
            return cartMapper.updateById(existing) > 0;
        }
        Cart cart = new Cart();
        cart.setUserId(userId);
        cart.setProductId(productId);
        cart.setQuantity(quantity);
        return cartMapper.insert(cart) > 0;
    }
    
    public boolean update(Long id, Integer quantity) {
        Cart cart = cartMapper.selectById(id);
        if (cart != null) {
            cart.setQuantity(quantity);
            return cartMapper.updateById(cart) > 0;
        }
        return false;
    }
    
    public boolean delete(Long id) {
        return cartMapper.deleteById(id) > 0;
    }
    
    private void fillCartInfo(Cart cart) {
        Product product = productMapper.selectById(cart.getProductId());
        if (product != null) {
            cart.setProductName(product.getName());
            cart.setPrice(product.getPrice());
            cart.setImage(product.getImage());
            cart.setMerchantId(product.getMerchantId());
        }
    }
}
