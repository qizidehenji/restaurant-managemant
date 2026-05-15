package com.work.restaurant.module.order.service.impl;

import com.work.restaurant.common.UserContext;
import com.work.restaurant.module.business.service.BusinessStatusService;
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
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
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
    @Resource
    private BusinessStatusService businessStatusService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderInfo create(OrderDTO dto) {
        businessStatusService.ensureOrderingAllowed();

        String tableNo = dto.getTableNo();
        List<OrderDTO.DishItem> dishList = dto.getDishList();
        String role = UserContext.getRole();
        Long userId = UserContext.getUserId();
        String incomingRemark = normalizeRemark(dto.getRemark());

        if (StringUtils.isBlank(tableNo)) {
            throw new RuntimeException("桌台号不能为空");
        }
        if (CollectionUtils.isEmpty(dishList)) {
            throw new RuntimeException("请至少选择一道菜品");
        }
        if ("CUSTOMER".equals(role) && userId == null) {
            throw new RuntimeException("顾客请先登录");
        }

        List<OrderInfo> tableOrders = orderMapper.listByTableNo(tableNo);
        List<OrderInfo> activeOrders = tableOrders.stream()
                .filter(this::isActiveOrder)
                .toList();

        if ("CUSTOMER".equals(role) && !canCustomerUseTable(activeOrders, userId)) {
            throw new RuntimeException("该桌台正在使用中，仅当前占用顾客可继续加单");
        }

        OrderInfo appendableOrder = orderMapper.getAppendableOrderByTableNo(tableNo);
        BigDecimal totalAll = BigDecimal.ZERO;

        for (OrderDTO.DishItem item : dishList) {
            Dish dish = getDishByName(item.getDishName());
            Integer quantity = item.getQuantity();
            if (quantity == null || quantity <= 0) {
                throw new RuntimeException("菜品数量必须大于 0");
            }

            BigDecimal itemTotal = dish.getPrice().multiply(BigDecimal.valueOf(quantity));
            totalAll = totalAll.add(itemTotal);

            if (appendableOrder != null) {
                OrderItem orderItem = new OrderItem();
                orderItem.setOrderId(appendableOrder.getId());
                orderItem.setDishId(dish.getId());
                orderItem.setDishName(dish.getDishName());
                orderItem.setPrice(dish.getPrice());
                orderItem.setQuantity(quantity);
                orderItemMapper.insert(orderItem);
            }
        }

        if (appendableOrder != null) {
            appendableOrder.setTotalAmount(appendableOrder.getTotalAmount().add(totalAll));
            if ("CUSTOMER".equals(role) && appendableOrder.getMemberId() == null) {
                appendableOrder.setMemberId(userId);
            }
            appendableOrder.setOrderRemark(mergeRemark(appendableOrder.getOrderRemark(), incomingRemark));
            orderMapper.updateOrder(appendableOrder);
            occupyTable(tableNo);
            return appendableOrder;
        }

        OrderInfo newOrder = new OrderInfo();
        newOrder.setOrderNo(IdUtil.getUUID());
        newOrder.setTableNo(tableNo);
        newOrder.setOrderStatus("0");
        newOrder.setTotalAmount(totalAll);
        newOrder.setCreateTime(new Date());
        newOrder.setOrderRemark(incomingRemark);
        newOrder.setRemindCount(0);
        newOrder.setMemberId("CUSTOMER".equals(role) ? userId : null);

        orderMapper.insert(newOrder);

        for (OrderDTO.DishItem item : dishList) {
            Dish dish = getDishByName(item.getDishName());
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(newOrder.getId());
            orderItem.setDishId(dish.getId());
            orderItem.setDishName(dish.getDishName());
            orderItem.setPrice(dish.getPrice());
            orderItem.setQuantity(item.getQuantity());
            orderItemMapper.insert(orderItem);
        }

        occupyTable(tableNo);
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
        Member member = resolveMember(role, userId, username);

        BigDecimal discountRate = BigDecimal.ONE;
        if (member != null) {
            discountRate = memberMapper.getMemberDiscountByMemberId(member.getId());
            if (discountRate == null || discountRate.compareTo(BigDecimal.ZERO) <= 0) {
                discountRate = BigDecimal.ONE;
            }
        }

        BigDecimal finalPayAmount = originalTotal.multiply(discountRate).setScale(2, RoundingMode.HALF_UP);
        Integer pointsAdded = originalTotal.intValue();
        LocalDateTime payTime = LocalDateTime.now();
        List<BigDecimal> actualPayShares = allocateActualPay(unPaidList, originalTotal, finalPayAmount);
        List<Integer> pointShares = allocatePointShares(unPaidList, originalTotal, pointsAdded);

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

        for (int i = 0; i < unPaidList.size(); i++) {
            OrderInfo order = unPaidList.get(i);
            if (member != null) {
                order.setMemberId(member.getId());
            }

            switch (StringUtils.defaultString(order.getOrderStatus())) {
                case "0" -> order.setOrderStatus("1");
                case "2" -> order.setOrderStatus("3");
                case "4" -> {
                    order.setOrderStatus("5");
                    order.setRemindCount(0);
                    order.setLastRemindTime(null);
                    order.setLastRemindBy(null);
                }
                default -> {
                }
            }

            order.setPayType(payType);
            order.setActualPay(actualPayShares.get(i));
            order.setPayTime(payTime);
            order.setPointsAdded(pointShares.get(i));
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

        releaseTableIfNoActiveOrders(tableNo);
    }

    @Override
    public List<OrderInfo> list(String tableNo) {
        if (StringUtils.isNotBlank(tableNo)) {
            return orderMapper.listByTableNo(tableNo);
        }
        return orderMapper.list();
    }

    @Override
    public List<OrderInfo> getMyOrders(Long uid) {
        List<OrderInfo> orderList = orderMapper.getMyOrders(Math.toIntExact(uid));
        for (OrderInfo order : orderList) {
            order.setItemList(orderItemMapper.findByOrderId(order.getId()));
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
        boolean startCooking = ("0".equals(currentStatus) && "2".equals(status))
                || ("1".equals(currentStatus) && "3".equals(status));
        boolean completeCooking = ("2".equals(currentStatus) && "4".equals(status))
                || ("3".equals(currentStatus) && "5".equals(status));

        if (!startCooking && !completeCooking) {
            throw new RuntimeException("非法的订单状态流转: " + currentStatus + " -> " + status);
        }

        order.setOrderStatus(status);
        if ("2".equals(status) || "3".equals(status)) {
            order.setStartTime(LocalDateTime.now());
        }
        if ("4".equals(status) || "5".equals(status)) {
            order.setCompleteTime(LocalDateTime.now());
            order.setRemindCount(0);
            order.setLastRemindTime(null);
            order.setLastRemindBy(null);
        }

        orderMapper.updateOrderWithTime(order);

        if ("5".equals(status)) {
            releaseTableIfNoActiveOrders(order.getTableNo());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remind(String orderNo) {
        OrderInfo order = orderMapper.findByOrderNo(orderNo);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (isCompleted(order.getOrderStatus())) {
            throw new RuntimeException("订单已完成，无需催餐");
        }

        order.setRemindCount((order.getRemindCount() == null ? 0 : order.getRemindCount()) + 1);
        order.setLastRemindTime(LocalDateTime.now());
        order.setLastRemindBy(StringUtils.defaultIfBlank(UserContext.getRole(), "UNKNOWN"));
        orderMapper.updateReminder(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearRemind(String orderNo) {
        OrderInfo order = orderMapper.findByOrderNo(orderNo);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        order.setRemindCount(0);
        order.setLastRemindTime(null);
        order.setLastRemindBy(null);
        orderMapper.updateReminder(order);
    }

    @Override
    public List<OrderInfo> listActiveReminders() {
        return orderMapper.listActiveReminders();
    }

    private Member resolveMember(String role, Long userId, String username) {
        Member member = null;
        if (StringUtils.isNotBlank(username)) {
            member = memberMapper.selectByAccountOrPhone(username, username);
            if (member != null && !"CUSTOMER".equals(member.getUserType())) {
                member = null;
            }
        } else if ("CUSTOMER".equals(role) && userId != null) {
            member = memberMapper.selectById(userId);
        }
        return member;
    }

    private boolean canCustomerUseTable(List<OrderInfo> activeOrders, Long userId) {
        if (CollectionUtils.isEmpty(activeOrders)) {
            return true;
        }
        return activeOrders.stream().allMatch(order -> userId.equals(order.getMemberId()));
    }

    private boolean isActiveOrder(OrderInfo order) {
        return order != null && !"5".equals(order.getOrderStatus());
    }

    private Dish getDishByName(String dishName) {
        Dish dish = dishMapper.getDishByName(dishName);
        if (dish == null) {
            throw new RuntimeException("菜品不存在: " + dishName);
        }
        return dish;
    }

    private void occupyTable(String tableNo) {
        TableInfo table = tableMapper.getByTableNo(tableNo);
        if (table != null && table.getStatus() != 1) {
            table.setStatus(1);
            tableMapper.updateStatus(table);
        }
    }

    private void releaseTableIfNoActiveOrders(String tableNo) {
        Long activeOrderCount = orderMapper.countActiveOrdersByTableNo(tableNo);
        if (activeOrderCount != null && activeOrderCount == 0) {
            TableInfo table = tableMapper.getByTableNo(tableNo);
            if (table != null) {
                table.setStatus(0);
                tableMapper.updateStatus(table);
            }
        }
    }

    private String normalizeRemark(String remark) {
        if (StringUtils.isBlank(remark)) {
            return null;
        }
        return StringUtils.abbreviate(remark.trim(), 500);
    }

    private String mergeRemark(String existingRemark, String incomingRemark) {
        if (StringUtils.isBlank(incomingRemark)) {
            return normalizeRemark(existingRemark);
        }
        if (StringUtils.isBlank(existingRemark)) {
            return incomingRemark;
        }
        return StringUtils.abbreviate(existingRemark.trim() + "\n" + incomingRemark, 500);
    }

    private boolean isCompleted(String orderStatus) {
        return "4".equals(orderStatus) || "5".equals(orderStatus);
    }

    private List<BigDecimal> allocateActualPay(List<OrderInfo> orders, BigDecimal originalTotal, BigDecimal finalPayAmount) {
        List<BigDecimal> shares = new ArrayList<>();
        BigDecimal remaining = finalPayAmount;

        for (int i = 0; i < orders.size(); i++) {
            if (i == orders.size() - 1) {
                shares.add(remaining);
                continue;
            }

            BigDecimal share = BigDecimal.ZERO;
            if (originalTotal.compareTo(BigDecimal.ZERO) > 0) {
                share = finalPayAmount
                        .multiply(orders.get(i).getTotalAmount())
                        .divide(originalTotal, 2, RoundingMode.HALF_UP);
            }
            if (share.compareTo(remaining) > 0) {
                share = remaining;
            }
            shares.add(share);
            remaining = remaining.subtract(share);
        }

        return shares;
    }

    private List<Integer> allocatePointShares(List<OrderInfo> orders, BigDecimal originalTotal, Integer totalPoints) {
        List<Integer> shares = new ArrayList<>();
        int remaining = totalPoints == null ? 0 : totalPoints;

        for (int i = 0; i < orders.size(); i++) {
            if (i == orders.size() - 1) {
                shares.add(remaining);
                continue;
            }

            int share = 0;
            if (originalTotal.compareTo(BigDecimal.ZERO) > 0 && totalPoints != null && totalPoints > 0) {
                share = BigDecimal.valueOf(totalPoints)
                        .multiply(orders.get(i).getTotalAmount())
                        .divide(originalTotal, 0, RoundingMode.DOWN)
                        .intValue();
            }
            if (share > remaining) {
                share = remaining;
            }
            shares.add(share);
            remaining -= share;
        }

        return shares;
    }
}
