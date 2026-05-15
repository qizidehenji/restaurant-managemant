package com.work.restaurant.module.order.mapper;

import com.work.restaurant.module.order.entity.OrderInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OrderMapper {

    void insert(OrderInfo order);

    void updatePay(OrderInfo order);

    OrderInfo getAppendableOrderByTableNo(String tableNo);

    List<OrderInfo> listUnPaidByTableNo(String tableNo);

    Long countActiveOrdersByTableNo(String tableNo);

    OrderInfo findByOrderNo(@Param("oid") String oid);

    List<OrderInfo> list();

    List<OrderInfo> listByTableNo(@Param("tableNo") String tableNo);

    List<OrderInfo> getMyOrders(Integer uid);

    void updateOrder(OrderInfo order);

    void updateStatus(@Param("orderNo") String orderNo, @Param("status") String status);

    void updateOrderWithTime(OrderInfo order);

    void updateReminder(OrderInfo order);

    List<OrderInfo> listActiveReminders();
}
