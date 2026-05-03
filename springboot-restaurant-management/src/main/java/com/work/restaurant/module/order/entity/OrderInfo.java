package com.work.restaurant.module.order.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Data
public class OrderInfo {
    private Long id;
    private String orderNo;
    private Long memberId;
    private String tableNo;
    private BigDecimal totalAmount;
    private String orderStatus;
    private Date createTime;
    private String payType;
    private BigDecimal actualPay; // 打折后的最终实付金额
    // 新增：封装订单菜品明细，纯业务扩展字段
    private List<OrderItem> itemList;
    // 收银员/结账操作人ID
    private Long cashierId;
    // 支付完成时间
    private LocalDateTime payTime;
    private Integer pointsAdded;
    // 开始制作时间
    private LocalDateTime startTime;
    // 制作完成时间
    private LocalDateTime completeTime;
}
