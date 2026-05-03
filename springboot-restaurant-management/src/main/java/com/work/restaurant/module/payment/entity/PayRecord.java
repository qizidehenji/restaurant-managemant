package com.work.restaurant.module.payment.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PayRecord {
    private Long id;
    private String tableNo;
    private String orderNo;
    private BigDecimal originalAmount;
    private BigDecimal discountAmount;
    private BigDecimal actualPay;
    private String payType;
    private Long memberId;
    private Integer isMember; // 0 散客 1 会员
    private LocalDateTime payTime;
    private Long cashierId;
}
