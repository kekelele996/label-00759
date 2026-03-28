package com.shop.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import javax.validation.constraints.*;
import java.time.LocalDateTime;

/**
 * 用户实体类
 * 存储用户基本信息，支持普通用户、商家、管理员三种角色
 */
@Data
@TableName("user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 用户名（登录账号） */
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 20, message = "用户名长度应在3-20字符之间")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "用户名只能包含字母、数字和下划线")
    private String username;
    
    /** 密码（MD5加密存储） */
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 32, message = "密码长度应在6-32字符之间")
    private String password;
    
    /** 用户昵称 */
    @Size(max = 50, message = "昵称不能超过50字符")
    private String nickname;
    
    /** 联系电话 */
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入正确的手机号")
    private String phone;
    
    /** 用户角色：0-普通用户 1-商家 2-管理员 */
    private Integer role;
    
    /** 账号状态：0-禁用 1-启用 */
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableLogic
    private Integer deleted;
}
