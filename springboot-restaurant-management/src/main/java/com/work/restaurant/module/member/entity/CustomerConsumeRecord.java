package com.work.restaurant.module.member.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CustomerConsumeRecord {
    private Long id;
    private Long memberId;
    private Long orderId;
    private BigDecimal consumeAmount;
    private LocalDateTime consumeTime;
    private Integer pointsAdded;
}
