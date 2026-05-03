package com.work.restaurant.module.order.mapper;

import com.work.restaurant.module.order.entity.OrderInfo;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface OrderMapper {

    // 新增订单
    void insert(OrderInfo order);

    // 支付更新
    void updatePay(OrderInfo order);

    // 根据桌台查未支付订单（追加菜品）
    OrderInfo getUnPaidOrderByTableNo(String tableNo);

    // 查询桌台所有未支付订单（结账）
    List<OrderInfo> listUnPaidByTableNo(String tableNo);

    // 根据订单号查询
    OrderInfo findByOrderNo(String oid);

    // 查询所有
    List<OrderInfo> list();

    // 查询我的订单
    List<OrderInfo> getMyOrders(Integer uid);

    // 更新订单（用于追加菜品后修改总价）
    void updateOrder(OrderInfo order);

    // 更新订单状态
    void updateStatus(String orderNo, String status);

    // 更新订单状态和时间
    void updateOrderWithTime(OrderInfo order);
}


