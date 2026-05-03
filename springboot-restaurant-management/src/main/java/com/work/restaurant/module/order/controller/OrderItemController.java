package com.work.restaurant.module.order.controller;

import com.work.restaurant.common.Result;
import com.work.restaurant.module.order.entity.OrderItem;
import com.work.restaurant.module.order.service.OrderItemService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/orderitem")
public class OrderItemController {

    @Resource
    private OrderItemService orderItemService;

    // 根据订单号查询明细接口
    @GetMapping("/list")
    public Result<List<OrderItem>> list(@RequestParam String orderNo) {
        List<OrderItem> itemList = orderItemService.listByOrderNo(orderNo);
        return Result.success(itemList);
    }
}
