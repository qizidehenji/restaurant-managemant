package com.work.restaurant.module.dish.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Category {
    private Long id;
    private String name;       // 分类名称
    private Integer sort;      // 排序
    private LocalDateTime createTime; // 创建时间
}
