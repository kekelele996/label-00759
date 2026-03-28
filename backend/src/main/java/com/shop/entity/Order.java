package com.shop.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单实体类
 * 存储订单基本信息，一个订单对应一个商家的多个商品
 */
@Data
@TableName("`order`")
public class Order {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 订单编号（UUID生成） */
    private String orderNo;
    
    /** 下单用户ID */
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    /** 商家ID */
    private Long merchantId;
    
    /** 订单总金额 */
    @DecimalMin(value = "0.01", message = "订单金额必须大于0")
    private BigDecimal totalAmount;
    
    /** 订单状态：0-待付款 1-待发货 2-已发货 3-已完成 4-已取消 */
    private OrderStatus status;
    
    /** 收货地址 */
    @NotBlank(message = "收货地址不能为空")
    @Size(max = 200, message = "收货地址不能超过200字符")
    private String address;
    
    /** 订单备注 */
    @Size(max = 200, message = "备注不能超过200字符")
    private String remark;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /** 支付时间 */
    private LocalDateTime payTime;
    
    /** 发货时间 */
    private LocalDateTime shipTime;
    
    @TableLogic
    private Integer deleted;
    
    /** 订单商品列表（非数据库字段） */
    @TableField(exist = false)
    private List<OrderItem> items;
    
    /** 买家昵称（非数据库字段） */
    @TableField(exist = false)
    private String userName;
    
    /** 商家昵称（非数据库字段） */
    @TableField(exist = false)
    private String merchantName;
}
