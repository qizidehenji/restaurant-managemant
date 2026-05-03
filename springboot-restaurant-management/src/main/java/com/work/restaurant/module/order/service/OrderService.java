package com.work.restaurant.module.order.service;

import com.work.restaurant.module.order.dto.OrderDTO;
import com.work.restaurant.module.order.entity.OrderInfo;
import java.util.List;

public interface OrderService {

    // 创建订单（点单）
    OrderInfo create(OrderDTO dto);

    // 统一支付方法
    void pay(String tableNo, String payType, String username);

    // 查询所有订单
    List<OrderInfo> list();

    // 查询我的订单
    // 修改为Long，和数据库主键、UserContext类型完全一致
    List<OrderInfo> getMyOrders(Long uid);

    // 更新订单状态
    void updateStatus(String orderNo, String status);
}
