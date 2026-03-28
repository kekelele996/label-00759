package com.shop.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品实体类
 * 存储商品的基本信息，包括名称、价格、库存等
 */
@Data
@TableName("product")
public class Product {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 所属商家ID */
    @NotNull(message = "商家ID不能为空")
    private Long merchantId;
    
    /** 商品分类ID */
    @NotNull(message = "分类ID不能为空")
    private Long categoryId;
    
    /** 商品名称 */
    @NotBlank(message = "商品名称不能为空")
    @Size(min = 2, max = 100, message = "商品名称长度应在2-100字符之间")
    private String name;
    
    /** 商品描述 */
    @Size(max = 500, message = "商品描述不能超过500字符")
    private String description;
    
    /** 商品价格 */
    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0.01", message = "价格必须大于0")
    @DecimalMax(value = "999999.99", message = "价格不能超过999999.99")
    private BigDecimal price;
    
    /** 库存数量 */
    @NotNull(message = "库存不能为空")
    @Min(value = 0, message = "库存不能为负数")
    @Max(value = 999999, message = "库存不能超过999999")
    private Integer stock;
    
    /** 商品图片URL */
    @NotBlank(message = "商品图片不能为空")
    private String image;
    
    /** 商品状态：0-下架 1-上架 */
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableLogic
    private Integer deleted;
    
    /** 分类名称（非数据库字段） */
    @TableField(exist = false)
    private String categoryName;
    
    /** 商家名称（非数据库字段） */
    @TableField(exist = false)
    private String merchantName;
}
