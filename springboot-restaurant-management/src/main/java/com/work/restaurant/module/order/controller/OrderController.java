package com.work.restaurant.module.order.controller;

import com.work.restaurant.common.Result;
import com.work.restaurant.common.UserContext;
import com.work.restaurant.module.order.dto.OrderDTO;
import com.work.restaurant.module.order.entity.OrderInfo;
import com.work.restaurant.module.order.service.OrderService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/order")
public class OrderController {

    @Resource
    private OrderService orderService;

    @PostMapping("/create")
    public Result<OrderInfo> create(@RequestBody OrderDTO dto) {
        return Result.success(orderService.create(dto));
    }

    @PostMapping("/pay")
    public Result<String> pay(
            @RequestParam String tableNo,
            @RequestParam String payType,
            @RequestParam(required = false) String username) {

        orderService.pay(tableNo, payType, username);
        return Result.success("支付成功");
    }

    @GetMapping("/list")
    public Result<List<OrderInfo>> list(@RequestParam(required = false) String tableNo) {
        return Result.success(orderService.list(tableNo));
    }

    @GetMapping("/my")
    public Result<List<OrderInfo>> getMyOrders() {
        Long userId = UserContext.getUserId();
        String role = UserContext.getRole();

        if (userId == null) {
            return Result.error("请先登录");
        }
        if (!"CUSTOMER".equals(role)) {
            return Result.error("仅顾客可查看个人订单");
        }

        return Result.success(orderService.getMyOrders(userId));
    }

    @PostMapping("/updateStatus")
    public Result<String> updateStatus(
            @RequestParam String orderNo,
            @RequestParam String status) {

        String role = UserContext.getRole();
        if (!"KITCHEN".equals(role) && !"ADMIN".equals(role)) {
            return Result.error("无权操作订单状态");
        }

        orderService.updateStatus(orderNo, status);
        return Result.success("订单状态更新成功");
    }

    @PostMapping("/remind")
    public Result<String> remind(@RequestParam String orderNo) {
        orderService.remind(orderNo);
        return Result.success("催餐提醒已发送");
    }

    @PostMapping("/clearRemind")
    public Result<String> clearRemind(@RequestParam String orderNo) {
        String role = UserContext.getRole();
        if (!"KITCHEN".equals(role) && !"WAITER".equals(role) && !"ADMIN".equals(role)) {
            return Result.error("当前角色无权处理催餐提醒");
        }
        orderService.clearRemind(orderNo);
        return Result.success("催餐提醒已处理");
    }

    @GetMapping("/reminders")
    public Result<List<OrderInfo>> listReminders() {
        return Result.success(orderService.listActiveReminders());
    }
}
