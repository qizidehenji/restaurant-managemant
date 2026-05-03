package com.work.restaurant.module.member.controller;

import com.work.restaurant.common.Result;
import com.work.restaurant.module.member.service.MemberService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 注销/离职接口控制器
 */
@RestController
@RequestMapping("/leave")
public class LogOutController {

    @Resource
    private MemberService memberService;

    // 员工离职注销
    @PostMapping("/staff")
    public Result staffLeave(@RequestParam String username,
                             @RequestParam String reason) {
        memberService.staffLeave(username, reason);
        return Result.success("员工离职注销成功，关联会员已禁用");
    }

    // 顾客注销会员卡（自动退款）
    @PostMapping("/customer")
    public Result customerCancel(@RequestParam String username,
                                 @RequestParam String reason) {
        memberService.customerCancelMember(username, reason);
        return Result.success("会员卡注销成功，余额已原路退款");
    }
}