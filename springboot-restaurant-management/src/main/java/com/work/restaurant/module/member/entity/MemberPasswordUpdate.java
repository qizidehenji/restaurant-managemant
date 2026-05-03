package com.work.restaurant.module.member.entity;

import lombok.Data;

@Data
public class MemberPasswordUpdate {
    private Long id;
    private String newPassword;
}
