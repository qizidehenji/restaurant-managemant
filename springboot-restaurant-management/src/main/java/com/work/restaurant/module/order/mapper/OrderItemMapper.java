package com.work.restaurant.module.order.mapper;
import com.work.restaurant.module.order.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface OrderItemMapper {

    // 批量插入订单项
    void batchInsert(List<OrderItem> list);

    // 【缺失的方法，现在补上】根据订单主键ID查询订单项
    List<OrderItem> findByOrderId(Long orderId);

    // 根据业务订单号orderNo查询订单项
    List<OrderItem> findByOrderNo(String orderNo);

    void insert(OrderItem orderItem);
}
