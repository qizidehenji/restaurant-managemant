package com.work.restaurant.module.member.dto;

import lombok.Data;

// 原生MyBatis：DTO不要加任何数据库相关注解
@Data
public class RestaurantStaffDTO {

    // 和前端传参、Controller接收、Service校验的字段完全对应
    private String staffAccount;
    private String phone;
    private String password;

    // 确认密码：仅后端校验，不参与数据库插入
    private String confirmPassword;

    private Integer status;

    private String staffName;
    private String role;
}
