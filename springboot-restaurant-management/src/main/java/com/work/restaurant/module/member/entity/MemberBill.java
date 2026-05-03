package com.work.restaurant.module.member.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class MemberBill {
    private Long id;
    private Long memberId;
    private Integer type; //1充值 2消费 3退款
    private BigDecimal amount;
    private BigDecimal beforeBalance;
    private BigDecimal afterBalance;
    private String orderNo;
    private LocalDateTime createTime;
    private String remark;
    private Integer pointsAdded; // 本次新增积分
}
