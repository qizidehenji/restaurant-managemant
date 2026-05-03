package com.work.restaurant.module.member.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Data
public class Member {
    private Long id;
    private String account;
    private String phone;
    private String password;
    private Integer points;
    private Integer levelId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 额外关联字段 方便前端展示
    private String levelName;
    private Double discountRate;

    // 关联字段
    private String userType; // STAFF / CUSTOMER
    private Long sourceId;

    // ================= 注销字段（完整定义） =================
    private Integer status;        // 1正常 0注销
    private LocalDateTime cancelTime;  // 注销时间
    private String cancelReason;      // 注销原因

    // ================= 钱包字段 =================
    private BigDecimal balance;       // 余额
    private BigDecimal totalRecharge;// 累计充值
    private String staffName;
    private String role;
    private String staffPhone;
    private LocalDateTime leaveTime;
    // 顾客扩展字段
    private String customerName;
    private String level_name;
    private String discount_rate;

// 一定要生成 Getter + Setter 方法！
}
