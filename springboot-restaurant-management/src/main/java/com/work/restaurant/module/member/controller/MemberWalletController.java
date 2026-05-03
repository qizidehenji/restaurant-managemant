package com.work.restaurant.module.member.controller;

import com.work.restaurant.common.Result;
import com.work.restaurant.module.member.dto.RechargeRecordQueryDTO;
import com.work.restaurant.module.member.service.MemberService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 会员钱包（充值/支付/账单）控制器
 */
@RestController
@RequestMapping("/memberwallet")
public class MemberWalletController {

    @Resource
    private MemberService memberService;

    // 会员充值
    @PostMapping("/recharge")
    public Result recharge(
            @RequestParam String username,
            @RequestParam String amount) {
        memberService.recharge(username, new BigDecimal(amount));
        return Result.success("充值成功");
    }

    // 批量充值
    @PostMapping("/batchRecharge")
    public Result batchRecharge(@RequestBody BatchRechargeDTO dto) {
        if (dto == null || dto.getUsernames() == null || dto.getUsernames().isEmpty()) {
            return Result.error("请选择要充值的会员");
        }
        if (dto.getAmount() == null || dto.getAmount().isEmpty()) {
            return Result.error("请输入充值金额");
        }

        try {
            memberService.batchRecharge(dto.getUsernames(), new BigDecimal(dto.getAmount()));
            return Result.success("批量充值成功，共充值 " + dto.getUsernames().size() + " 人");
        } catch (Exception e) {
            return Result.error("批量充值失败：" + e.getMessage());
        }
    }

    // 查询钱包信息+账单流水
    @GetMapping("/wallet")
    public Result getWalletInfo(@RequestParam String username) {
        Map<String, Object> wallet = memberService.getMemberWalletInfo(username);
        return Result.success(wallet);
    }

    // 查询充值记录（支持筛选）
    @PostMapping("/recharge/records")
    public Result getRechargeRecords(@RequestBody(required = false) RechargeRecordQueryDTO query) {
        try {
            Map<String, Object> records = memberService.getRechargeRecords(query);
            return Result.success(records);
        } catch (Exception e) {
            return Result.error("查询充值记录失败：" + e.getMessage());
        }
    }

    /**
     * 批量充值DTO
     */
    public static class BatchRechargeDTO {
        private List<String> usernames;
        private String amount;

        public List<String> getUsernames() {
            return usernames;
        }

        public void setUsernames(List<String> usernames) {
            this.usernames = usernames;
        }

        public String getAmount() {
            return amount;
        }

        public void setAmount(String amount) {
            this.amount = amount;
        }
    }
}
