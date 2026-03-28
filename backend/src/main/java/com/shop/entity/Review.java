package com.shop.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import javax.validation.constraints.*;
import java.time.LocalDateTime;

/**
 * 商品评价实体类
 */
@Data
@TableName("review")
public class Review {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 评价用户ID */
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    /** 商品ID */
    @NotNull(message = "商品ID不能为空")
    private Long productId;
    
    /** 订单ID */
    @NotNull(message = "订单ID不能为空")
    private Long orderId;
    
    /** 评价内容 */
    @NotBlank(message = "评价内容不能为空")
    @Size(max = 500, message = "评价内容不能超过500字符")
    private String content;
    
    /** 评分：1-5星 */
    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分最低1星")
    @Max(value = 5, message = "评分最高5星")
    private Integer rating;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /** 用户昵称（非数据库字段） */
    @TableField(exist = false)
    private String userName;
    
    /** 商品名称（非数据库字段） */
    @TableField(exist = false)
    private String productName;
}
