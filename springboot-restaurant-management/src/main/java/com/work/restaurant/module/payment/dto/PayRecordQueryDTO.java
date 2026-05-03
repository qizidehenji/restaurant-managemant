package com.work.restaurant.module.payment.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PayRecordQueryDTO {
    private String tableNo;            // 桌号
    private String payType;            // 支付方式
    private Integer isMember;          // 0=散客 1=会员 null=全部
    private LocalDateTime startTime;   // 开始时间
    private LocalDateTime endTime;     // 结束时间
    private String orderNo;            // 订单号
    private Integer page = 1;          // 页码，默认第1页
    private Integer size = 20;         // 每页大小，默认20条
}

