package com.shop.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 购物车实体类
 */
@Data
@TableName("cart")
public class Cart {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 用户ID */
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    /** 商品ID */
    @NotNull(message = "商品ID不能为空")
    private Long productId;
    
    /** 购买数量 */
    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量至少为1")
    @Max(value = 999, message = "数量不能超过999")
    private Integer quantity;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /** 商品名称（非数据库字段） */
    @TableField(exist = false)
    private String productName;
    
    /** 商品价格（非数据库字段） */
    @TableField(exist = false)
    private BigDecimal price;
    
    /** 商品图片（非数据库字段） */
    @TableField(exist = false)
    private String image;
    
    /** 商家ID（非数据库字段） */
    @TableField(exist = false)
    private Long merchantId;
}
