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
    private BigDecimal actualPay;
    private String orderRemark;
    private Integer remindCount;
    private LocalDateTime lastRemindTime;
    private String lastRemindBy;
    private List<OrderItem> itemList;
    private Long cashierId;
    private LocalDateTime payTime;
    private Integer pointsAdded;
    private LocalDateTime startTime;
    private LocalDateTime completeTime;
}
