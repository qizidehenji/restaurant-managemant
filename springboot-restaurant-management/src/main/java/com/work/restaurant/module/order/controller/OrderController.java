package com.work.restaurant.module.order.controller;

import com.work.restaurant.common.Result;
import com.work.restaurant.common.UserContext;
import com.work.restaurant.module.order.dto.OrderDTO;
import com.work.restaurant.module.order.entity.OrderInfo;
import com.work.restaurant.module.order.service.OrderService;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/order") // 核心：所有订单接口统一前缀 /order
public class OrderController {

    @Resource
    private OrderService orderService;

    // 1. 创建订单（原有）
    @PostMapping("/create")
    public Result<OrderInfo> easyOrder(@RequestBody OrderDTO dto){
        return Result.success(orderService.create(dto));
    }

    // 2. 订单支付（原有）
    /**
     * 统一订单支付接口
     * @param tableNo 桌台号（必填）
     * @param payType 支付类型 WECHAT/ALIPAY/CASH/BALANCE（必填）
     * @param username 会员手机号（可选：员工代付传，顾客本人下单不传）
     */
    @PostMapping("/pay")
    public Result<String> easyPay(
            @RequestParam String tableNo,
            @RequestParam String payType,
            @RequestParam(required = false) String username) {

        orderService.pay(tableNo, payType, username);
        return Result.success("支付成功");
    }

    // 3. 新增：查询所有订单列表（/order/list）
    @GetMapping("/list")
    public Result<List<OrderInfo>> list() {
        List<OrderInfo> orderList = orderService.list();
        return Result.success(orderList);
    }

    // 4. 新增：查询当前登录人自己的订单（/order/my）
    @GetMapping("/my")
    public Result<List<OrderInfo>> getMyOrders() {
        // 直接从全局UserContext拿登录信息，不用request
        Long userId = UserContext.getUserId();
        String role = UserContext.getRole();

        // 非法拦截
        if(userId == null){
            return Result.error("请先登录");
        }
        if(!"CUSTOMER".equals(role)){
            return Result.error("仅顾客可查看个人订单");
        }

        // 调用服务层查询
        List<OrderInfo> list = orderService.getMyOrders(userId);
        return Result.success(list);
    }

    // 5. 新增：更新订单状态（/order/updateStatus）
    @PostMapping("/updateStatus")
    public Result<String> updateStatus(
            @RequestParam String orderNo,
            @RequestParam String status) {

        // 权限控制：只有厨师或管理员可以更新订单状态
        String role = UserContext.getRole();
        if (!"KITCHEN".equals(role) && !"ADMIN".equals(role)) {
            return Result.error("无权操作订单状态");
        }

        orderService.updateStatus(orderNo, status);
        return Result.success("订单状态更新成功");
    }
}

