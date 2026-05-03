package com.work.restaurant.module.member.entity;

public class MemberQuery {
    // 通用条件
    private Long userId; // 用于顾客查询自己
    private String account; // 收银员查询
    private String phone; // 收银员查询
    // 分页（可选）
    private Integer pageNum;
    private Integer pageSize;

    // getter/setter
}
