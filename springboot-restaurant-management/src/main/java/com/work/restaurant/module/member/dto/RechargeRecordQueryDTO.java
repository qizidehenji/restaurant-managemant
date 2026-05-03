package com.work.restaurant.module.member.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class RechargeRecordQueryDTO {
    private Long memberId;             // 会员ID
    private String memberAccount;      // 会员账号
    private String payType;            // 支付方式
    private LocalDateTime startTime;   // 开始时间
    private LocalDateTime endTime;     // 结束时间
    private Integer page = 1;          // 页码，默认第1页
    private Integer size = 20;         // 每页大小，默认20条
}

