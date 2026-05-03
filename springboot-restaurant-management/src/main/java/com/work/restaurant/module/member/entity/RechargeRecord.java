package com.work.restaurant.module.member.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class RechargeRecord {
    private Long id;
    private Long memberId;
    private BigDecimal amount;
    private LocalDateTime rechargeTime;
    private String payType;
    private Long staffId;
    private String remark;

    // 以下为非数据库字段，用于返回前端展示
    private String memberAccount;      // 会员账号
    private String memberName;         // 会员姓名
    private String staffName;          // 操作员姓名
}
