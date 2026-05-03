package com.work.restaurant.module.order.entity;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class OrderItem {
    // 订单ID（对应数据库order_id字段）
    private Long orderId;
    // 菜品ID
    private Long dishId;
    // 菜品名称
    private String dishName;
    // 菜品单价
    private BigDecimal price;
    // 购买数量
    private Integer quantity;
}
