package com.work.restaurant.module.order.service.impl;

import com.work.restaurant.common.UserContext;
import com.work.restaurant.module.dish.entity.Dish;
import com.work.restaurant.module.dish.mapper.DishMapper;
import com.work.restaurant.module.member.entity.CustomerConsumeRecord;
import com.work.restaurant.module.member.entity.Member;
import com.work.restaurant.module.member.entity.MemberBill;
import com.work.restaurant.module.member.mapper.CustomerConsumeRecordMapper;
import com.work.restaurant.module.member.mapper.MemberBillMapper;
import com.work.restaurant.module.member.mapper.MemberMapper;
import com.work.restaurant.module.order.dto.OrderDTO;
import com.work.restaurant.module.order.entity.OrderInfo;
import com.work.restaurant.module.order.entity.OrderItem;
import com.work.restaurant.module.order.mapper.OrderItemMapper;
import com.work.restaurant.module.order.mapper.OrderMapper;
import com.work.restaurant.module.order.service.OrderService;
import com.work.restaurant.module.payment.entity.PayRecord;
import com.work.restaurant.module.payment.mapper.PayRecordMapper;
import com.work.restaurant.module.table.entity.TableInfo;
import com.work.restaurant.module.table.mapper.TableMapper;
import com.work.restaurant.util.IdUtil;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    @Resource
    private TableMapper tableMapper;
    @Resource
    private OrderMapper orderMapper;
    @Resource
    private MemberBillMapper memberBillMapper;
    @Resource
    private OrderItemMapper orderItemMapper;
    @Resource
    private DishMapper dishMapper;
    @Resource
    private MemberMapper memberMapper;
    @Resource
    private PayRecordMapper payRecordMapper;
    @Resource
    private CustomerConsumeRecordMapper customerConsumeRecordMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderInfo create(OrderDTO dto) {
        String tableNo = dto.getTableNo();
        List<OrderDTO.DishItem> dishList = dto.getDishList();

        String role = UserContext.getRole();
        Long userId = UserContext.getUserId();

        if ("CUSTOMER".equals(role) && userId == null) {
            throw new RuntimeException("顾客请先登录");
        }

        OrderInfo existOrder = orderMapper.getUnPaidOrderByTableNo(tableNo);
        BigDecimal totalAll = BigDecimal.ZERO;

        for (OrderDTO.DishItem item : dishList) {
            String dishName = item.getDishName();
            Integer num = item.getQuantity();

            Dish dish = getDishByName(dishName);
            if (dish == null) {
                throw new RuntimeException("菜品不存在：" + dishName);
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setDishId(dish.getId());
            orderItem.setDishName(dish.getDishName());
            orderItem.setPrice(dish.getPrice());
            orderItem.setQuantity(num);

            BigDecimal itemTotal = dish.getPrice().multiply(BigDecimal.valueOf(num));
            totalAll = totalAll.add(itemTotal);

            if (existOrder != null) {
                orderItem.setOrderId(existOrder.getId());
                orderItemMapper.insert(orderItem);
            }
        }

        if (existOrder != null) {
            existOrder.setTotalAmount(existOrder.getTotalAmount().add(totalAll));

            if ("CUSTOMER".equals(role) && existOrder.getMemberId() == null) {
                existOrder.setMemberId(userId);
            }

            orderMapper.updateOrder(existOrder);

            TableInfo table = tableMapper.getByTableNo(tableNo);
            if (table != null && table.getStatus() == 0) {
                table.setStatus(1);
                tableMapper.updateStatus(table);
            }

            return existOrder;
        }

        String orderNo = IdUtil.getUUID();
        OrderInfo newOrder = new OrderInfo();
        newOrder.setOrderNo(orderNo);
        newOrder.setTableNo(tableNo);
        newOrder.setOrderStatus("0");
        newOrder.setTotalAmount(totalAll);
        newOrder.setCreateTime(new Date());

        if ("CUSTOMER".equals(role)) {
            newOrder.setMemberId(userId);
        } else {
            newOrder.setMemberId(null);
        }

        orderMapper.insert(newOrder);
        Long orderId = newOrder.getId();

        for (OrderDTO.DishItem item : dishList) {
            Dish dish = getDishByName(item.getDishName());

            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(orderId);
            orderItem.setDishId(dish.getId());
            orderItem.setDishName(dish.getDishName());
            orderItem.setPrice(dish.getPrice());
            orderItem.setQuantity(item.getQuantity());

            orderItemMapper.insert(orderItem);
        }

        TableInfo table = tableMapper.getByTableNo(tableNo);
        if (table != null) {
            table.setStatus(1);
            tableMapper.updateStatus(table);
        }

        return newOrder;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pay(String tableNo, String payType, String username) {
        List<OrderInfo> unPaidList = orderMapper.listUnPaidByTableNo(tableNo);
        if (CollectionUtils.isEmpty(unPaidList)) {
            throw new RuntimeException("该桌台暂无待结账订单");
        }

        BigDecimal originalTotal = unPaidList.stream()
                .map(OrderInfo::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        String role = UserContext.getRole();
        Long userId = UserContext.getUserId();
        Member member = null;

        if (StringUtils.isNotBlank(username)) {
            member = memberMapper.selectByAccountOrPhone(username, username);

            if (member != null && !"CUSTOMER".equals(member.getUserType())) {
                System.out.println("警告：账号 " + username + " 不是顾客账号，将作为非会员处理");
                member = null;
            }

            if (member == null) {
                System.out.println("提示：未找到会员 " + username + "，将作为非会员处理");
            }
        } else {
            if ("CUSTOMER".equals(role) && userId != null) {
                member = memberMapper.selectById(userId);
            }
        }

        BigDecimal discountRate = BigDecimal.ONE;
        if (member != null) {
            discountRate = memberMapper.getMemberDiscountByMemberId(member.getId());
            if (discountRate == null || discountRate.compareTo(BigDecimal.ZERO) <= 0) {
                discountRate = BigDecimal.ONE;
            }
        }

        BigDecimal finalPayAmount = originalTotal.multiply(discountRate);
        Integer pointsAdded = originalTotal.intValue();
        LocalDateTime payTime = LocalDateTime.now();

        if ("BALANCE".equals(payType)) {
            if (member == null) {
                throw new RuntimeException("余额支付必须指定会员账号");
            }
            if (member.getBalance().compareTo(finalPayAmount) < 0) {
                throw new RuntimeException("会员卡余额不足，支付失败");
            }

            BigDecimal newBalance = member.getBalance().subtract(finalPayAmount);
            memberMapper.updateBalance(member.getId(), newBalance);

            MemberBill balanceBill = new MemberBill();
            balanceBill.setMemberId(member.getId());
            balanceBill.setType(2);
            balanceBill.setAmount(finalPayAmount);
            balanceBill.setBeforeBalance(member.getBalance());
            balanceBill.setAfterBalance(newBalance);
            balanceBill.setOrderNo(unPaidList.get(0).getOrderNo());
            balanceBill.setRemark("会员卡余额支付");
            balanceBill.setCreateTime(payTime);
            memberBillMapper.insertBill(balanceBill);
        }

        for (OrderInfo order : unPaidList) {
            if (member != null) {
                order.setMemberId(member.getId());
            }

            String currentStatus = order.getOrderStatus();
            if ("0".equals(currentStatus)) {
                order.setOrderStatus("1");
            } else if ("2".equals(currentStatus)) {
                order.setOrderStatus("3");
            } else if ("4".equals(currentStatus)) {
                order.setOrderStatus("5");
            }

            order.setPayType(payType);
            order.setActualPay(finalPayAmount);
            order.setPayTime(payTime);
            order.setPointsAdded(pointsAdded);

            if (!"CUSTOMER".equals(role)) {
                order.setCashierId(userId);
            }
            orderMapper.updatePay(order);
        }

        if (member != null) {
            member.setPoints(member.getPoints() + pointsAdded);
            memberMapper.updateById(member);

            CustomerConsumeRecord record = new CustomerConsumeRecord();
            record.setMemberId(member.getId());
            record.setOrderId(unPaidList.get(0).getId());
            record.setConsumeAmount(finalPayAmount);
            record.setConsumeTime(payTime);
            record.setPointsAdded(pointsAdded);
            customerConsumeRecordMapper.insert(record);

            if (!"BALANCE".equals(payType)) {
                MemberBill payBill = new MemberBill();
                payBill.setMemberId(member.getId());
                payBill.setType(1);
                payBill.setAmount(finalPayAmount);
                payBill.setBeforeBalance(BigDecimal.ZERO);
                payBill.setAfterBalance(BigDecimal.ZERO);
                payBill.setOrderNo(unPaidList.get(0).getOrderNo());
                payBill.setRemark("桌号" + tableNo + " 消费支付");
                payBill.setCreateTime(payTime);
                memberBillMapper.insertBill(payBill);
            }
        }

        PayRecord payRecord = new PayRecord();
        payRecord.setTableNo(tableNo);
        payRecord.setOrderNo(unPaidList.get(0).getOrderNo());
        payRecord.setOriginalAmount(originalTotal);
        payRecord.setDiscountAmount(originalTotal.subtract(finalPayAmount));
        payRecord.setActualPay(finalPayAmount);
        payRecord.setPayType(payType);
        payRecord.setPayTime(payTime);
        payRecord.setCashierId(userId);

        if (member != null) {
            payRecord.setMemberId(member.getId());
            payRecord.setIsMember(1);
        } else {
            payRecord.setMemberId(null);
            payRecord.setIsMember(0);
        }

        payRecordMapper.insert(payRecord);

        System.out.println("=== 支付完成 ===");
        System.out.println("桌号: " + tableNo);
        System.out.println("支付方式: " + payType);
        System.out.println("是否会员: " + (member != null ? "是" : "否"));
        System.out.println("订单数量: " + unPaidList.size());

        boolean shouldReleaseTable = false;
        for (OrderInfo order : unPaidList) {
            if ("5".equals(order.getOrderStatus())) {
                shouldReleaseTable = true;
                break;
            }
        }

        if (shouldReleaseTable) {
            System.out.println("========================================");
            System.out.println("检测到订单状态为5，开始释放桌台...");
            System.out.println("桌号: " + tableNo);

            TableInfo table = tableMapper.getByTableNo(tableNo);
            if (table != null) {
                System.out.println("找到桌台记录:");
                System.out.println("  - 桌台ID: " + table.getId());
                System.out.println("  - 当前状态: " + table.getStatus() + " (0=空闲, 1=占用)");

                table.setStatus(0);
                int result = tableMapper.updateStatus(table);
                System.out.println("SQL执行结果: " + result + " 行受影响");
                System.out.println("✓ 桌台释放成功！新状态: 0 (空闲)");
                System.out.println("========================================");
            } else {
                System.err.println("✗ 错误：未找到桌台 " + tableNo);
                System.err.println("========================================");
            }
        }
    }

    @Override
    public List<OrderInfo> list() {
        return orderMapper.list();
    }

    @Override
    public List<OrderInfo> getMyOrders(Long uid) {
        List<OrderInfo> orderList = orderMapper.getMyOrders(Math.toIntExact(uid));
        for (OrderInfo order : orderList) {
            List<OrderItem> itemList = orderItemMapper.findByOrderId(order.getId());
            order.setItemList(itemList);
        }
        return orderList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(String orderNo, String status) {
        OrderInfo order = orderMapper.findByOrderNo(orderNo);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        String currentStatus = order.getOrderStatus();
        System.out.println("=== 订单状态更新 ===");
        System.out.println("订单号: " + orderNo);
        System.out.println("当前状态: " + currentStatus);
        System.out.println("目标状态: " + status);
        System.out.println("桌号: " + order.getTableNo());

        // 状态转换规则：
        // 0 -> 2 (待制作未支付 -> 制作中未支付) [厨师开始制作]
        // 1 -> 3 (待制作已支付 -> 制作中已支付) [厨师开始制作]
        // 2 -> 4 (制作中未支付 -> 已完成未支付) [厨师完成]
        // 2 -> 3 (制作中未支付 -> 制作中已支付) [顾客支付] - 这个由pay方法处理
        // 3 -> 5 (制作中已支付 -> 已完成已支付) [厨师完成]
        // 4 -> 5 (已完成未支付 -> 已完成已支付) [顾客支付] - 这个由pay方法处理

        // 厨师操作：开始制作
        if (("0".equals(currentStatus) || "1".equals(currentStatus)) && ("2".equals(status) || "3".equals(status))) {
            // 验证：0只能转2，1只能转3
            if ("0".equals(currentStatus) && !"2".equals(status)) {
                throw new RuntimeException("待制作未支付订单只能转为制作中未支付状态");
            }
            if ("1".equals(currentStatus) && !"3".equals(status)) {
                throw new RuntimeException("待制作已支付订单只能转为制作中已支付状态");
            }
        }
        // 厨师操作：完成制作
        else if (("2".equals(currentStatus) || "3".equals(currentStatus)) && ("4".equals(status) || "5".equals(status))) {
            // 验证：2只能转4，3只能转5
            if ("2".equals(currentStatus) && !"4".equals(status)) {
                throw new RuntimeException("制作中未支付订单只能转为已完成未支付状态");
            }
            if ("3".equals(currentStatus) && !"5".equals(status)) {
                throw new RuntimeException("制作中已支付订单只能转为已完成已支付状态");
            }
        }
        else {
            throw new RuntimeException("非法的状态转换：" + currentStatus + " -> " + status);
        }

        order.setOrderStatus(status);

        // 记录开始制作时间
        if ("2".equals(status) || "3".equals(status)) {
            order.setStartTime(LocalDateTime.now());
        }

        // 记录完成制作时间
        if ("4".equals(status) || "5".equals(status)) {
            order.setCompleteTime(LocalDateTime.now());
        }

        orderMapper.updateOrderWithTime(order);
        System.out.println("订单状态更新成功");

        // 只有当订单状态变为5（已完成已支付）时，才释放桌台
        if ("5".equals(status)) {
            System.out.println("检测到状态为5，开始释放桌台: " + order.getTableNo());
            TableInfo table = tableMapper.getByTableNo(order.getTableNo());
            if (table != null) {
                System.out.println("找到桌台，当前状态: " + table.getStatus());
                table.setStatus(0);
                tableMapper.updateStatus(table);
                System.out.println("桌台释放成功，新状态: 0");
            } else {
                System.err.println("警告：未找到桌台 " + order.getTableNo());
            }
        }

        System.out.println("=== 订单状态更新完成 ===");
    }

    private Dish getDishByName(String dishName) {
        Dish dish = dishMapper.getDishByName(dishName);
        if (dish == null) {
            throw new RuntimeException("菜品【" + dishName + "】不存在");
        }
        return dish;
    }
}
