package com.work.restaurant.module.member.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 员工注册请求DTO
 */
@Data
public class StaffRegisterDTO {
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
