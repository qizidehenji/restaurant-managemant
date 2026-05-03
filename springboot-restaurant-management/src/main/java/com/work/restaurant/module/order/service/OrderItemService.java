package com.work.restaurant.module.order.service;
import com.work.restaurant.module.order.entity.OrderItem;
import java.util.List;

public interface OrderItemService {
    // 根据 订单号order_no 查询订单项（适配前端传参）
    List<OrderItem> listByOrderNo(String orderNo);
    List<OrderItem> findByOrderId(Long orderId);
}
