package com.work.restaurant.module.table.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TableInfo {
    private Long id;
    private String tableNo;
    private Integer status;

    // 以下为非数据库字段，用于显示订单信息
    private Boolean hasOrder;              // 是否有订单
    private String orderNo;                // 订单号
    private BigDecimal totalAmount;        // 订单总金额
    private String orderStatus;            // 订单状态
    private LocalDateTime createTime;      // 订单创建时间
    private Integer dishCount;             // 菜品数量
}

