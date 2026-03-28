package com.shop.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.entity.User;
import com.shop.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import cn.hutool.crypto.SecureUtil;

/**
 * 用户服务类
 * 处理用户登录、注册、商家管理等业务逻辑
 */
@Service
public class UserService {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private final UserMapper userMapper;
    
    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }
    
    /**
     * 用户登录
     * @param username 用户名
     * @param password 明文密码
     * @return 登录成功返回用户信息（不含密码），失败返回null
     */
    public User login(String username, String password) {
        log.info("用户登录尝试: {}", username);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username)
               .eq(User::getPassword, SecureUtil.md5(password));
        User user = userMapper.selectOne(wrapper);
        if (user != null && user.getStatus() == 1) {
            log.info("用户登录成功: {}, 角色: {}", username, user.getRole());
            user.setPassword(null); // 清除密码，不返回给前端
            return user;
        }
        log.warn("用户登录失败: {}", username);
        return null;
    }
    
    /**
     * 用户注册
     * @param user 用户信息（包含明文密码）
     * @return 注册成功返回true，用户名已存在返回false
     */
    public boolean register(User user) {
        log.info("用户注册: {}", user.getUsername());
        
        // 检查用户名是否已存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, user.getUsername());
        if (userMapper.selectCount(wrapper) > 0) {
            log.warn("用户名已存在: {}", user.getUsername());
            return false;
        }
        
        // 密码MD5加密存储
        user.setPassword(SecureUtil.md5(user.getPassword()));
        user.setStatus(1);
        user.setDeleted(0);
        boolean result = userMapper.insert(user) > 0;
        log.info("用户注册{}: {}", result ? "成功" : "失败", user.getUsername());
        return result;
    }
    
    /**
     * 分页获取商家列表
     * @param page 页码
     * @param size 每页数量
     * @return 商家分页数据
     */
    public Page<User> getMerchants(int page, int size) {
        Page<User> p = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getRole, 1).orderByDesc(User::getCreateTime);
        Page<User> result = userMapper.selectPage(p, wrapper);
        // 清除密码信息
        result.getRecords().forEach(u -> u.setPassword(null));
        return result;
    }
    
    /**
     * 添加商家
     * @param user 商家信息
     * @return 添加成功返回true
     */
    public boolean addMerchant(User user) {
        log.info("添加商家: {}", user.getUsername());
        user.setRole(1);
        return register(user);
    }
    
    /**
     * 删除商家（逻辑删除）
     * @param id 商家ID
     * @return 删除成功返回true
     */
    public boolean deleteMerchant(Long id) {
        log.info("删除商家: {}", id);
        return userMapper.deleteById(id) > 0;
    }
    
    /**
     * 更新商家信息
     * @param user 商家信息（如果密码为空则不更新密码）
     * @return 更新成功返回true
     */
    public boolean updateMerchant(User user) {
        log.info("更新商家: {}", user.getId());
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(SecureUtil.md5(user.getPassword()));
        } else {
            user.setPassword(null); // 不更新密码
        }
        return userMapper.updateById(user) > 0;
    }
    
    /**
     * 根据ID获取用户
     * @param id 用户ID
     * @return 用户信息
     */
    public User getById(Long id) {
        return userMapper.selectById(id);
    }
}
