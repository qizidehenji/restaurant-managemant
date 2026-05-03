package com.work.restaurant.module.order.service.impl;
import com.work.restaurant.module.order.entity.OrderItem;
import com.work.restaurant.module.order.mapper.OrderItemMapper;
import com.work.restaurant.module.order.service.OrderItemService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import java.util.List;

@Service
public class OrderItemServiceImpl implements OrderItemService {

    @Resource
    private OrderItemMapper orderItemMapper;

    @Override
    public List<OrderItem> listByOrderNo(String orderNo) {
        if(orderNo == null || orderNo.isBlank()){
            throw new RuntimeException("订单号不能为空");
        }
        // 直接调用上面写好的关联查询
        return orderItemMapper.findByOrderNo(orderNo);
    }

    @Override
    public List<OrderItem> findByOrderId(Long orderId) {
        return orderItemMapper.findByOrderId(orderId);
    }
}
