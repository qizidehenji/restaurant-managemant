package com.work.restaurant.module.member.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class CustomerRegisterDTO {

    // 顾客注册：手机号
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式错误")
    private String phone;

    // 顾客姓名
    @NotBlank(message = "姓名不能为空")
    private String customerName;

    // 密码
    @NotBlank(message = "密码不能为空")
    private String password;

    // 确认密码
    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;


    // 员工注册 内部静态类
    @Data
    public static class StaffRegisterDTO {
        @NotBlank(message = "员工账号不能为空")
        private String staffAccount;

        @NotBlank(message = "姓名不能为空")
        private String staffName;


        @NotBlank(message = "手机号不能为空")
        @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式错误")
        private String phone;

        @NotBlank(message = "角色不能为空")
        private String role;

        @NotBlank(message = "密码不能为空")
        private String password;

        @NotBlank(message = "确认密码不能为空")
        private String confirmPassword;
    }
}