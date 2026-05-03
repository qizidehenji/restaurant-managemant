package com.work.restaurant.module.dish.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Dish {
    /** 菜品ID */
    private Long id;
    /** 菜品名称 */
    private String dishName;
    /** 菜品分类ID */
    private Long categoryId;
    /** 菜品分类名称（非数据库字段，用于返回前端） */
    private String categoryName;
    /** 菜品价格 */
    private BigDecimal price;
    /** 菜品图片OSS地址 */
    private String imageUrl;
    /** 菜品描述 */
    private String description;
    /** 状态：0-下架 1-上架 */
    private Integer status;
    /** 创建时间 */
    private LocalDateTime createTime;
    /** 更新时间 */
    private LocalDateTime updateTime;
    /** 创建人（店长ID） */
    private Long createBy;
    /** 更新人（店长ID） */
    private Long updateBy;
}
