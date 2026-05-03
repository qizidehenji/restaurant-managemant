package com.work.restaurant.module.member.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class RestaurantStaff {
    private Long id;
    private String staffAccount;
    // 新增兼容字段，接收前端username传参
    private String username;
    private String password;
    private String staffName;
    private String role;
    private String phone;
    private String confirmPassword;
    private Integer status;
    private Long memberId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private LocalDateTime leaveTime;
}