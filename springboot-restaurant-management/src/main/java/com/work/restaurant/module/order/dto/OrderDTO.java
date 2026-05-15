package com.work.restaurant.module.order.dto;

import lombok.Data;

import java.util.List;

@Data
public class OrderDTO {
    private String tableNo;
    private List<DishItem> dishList;
    private String remark;

    @Data
    public static class DishItem {
        private String dishName;
        private Integer quantity;
    }
}
