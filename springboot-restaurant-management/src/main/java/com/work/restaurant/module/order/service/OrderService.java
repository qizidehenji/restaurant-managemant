package com.work.restaurant.module.order.service;

import com.work.restaurant.module.order.dto.OrderDTO;
import com.work.restaurant.module.order.entity.OrderInfo;

import java.util.List;

public interface OrderService {

    OrderInfo create(OrderDTO dto);

    void pay(String tableNo, String payType, String username);

    List<OrderInfo> list(String tableNo);

    List<OrderInfo> getMyOrders(Long uid);

    void updateStatus(String orderNo, String status);

    void remind(String orderNo);

    void clearRemind(String orderNo);

    List<OrderInfo> listActiveReminders();
}
