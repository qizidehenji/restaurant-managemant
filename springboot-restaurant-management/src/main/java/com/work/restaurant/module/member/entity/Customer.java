package com.work.restaurant.module.member.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Customer {
    private Long id;
    private String customerAccount;
    private String password;
    private String customerName;
    private String phone;
    private Integer status;
    private Long memberId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private LocalDateTime cancelTime;
}

