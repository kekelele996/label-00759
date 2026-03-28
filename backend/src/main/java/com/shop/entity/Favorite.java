package com.shop.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 收藏实体类
 */
@Data
@TableName("favorite")
public class Favorite {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 用户ID */
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    /** 商品ID */
    @NotNull(message = "商品ID不能为空")
    private Long productId;
    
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
}
