package com.work.restaurant.module.order.dto;

import lombok.Data;

import java.util.List;

@Data
public class OrderDTO {
    private String tableNo;
    // 新增：菜品列表，支持一次点多个菜
    private List<DishItem> dishList;

    // 内部菜品子对象
    @Data
    public static class DishItem {
        private String dishName;
        private Integer quantity;
    }
}
