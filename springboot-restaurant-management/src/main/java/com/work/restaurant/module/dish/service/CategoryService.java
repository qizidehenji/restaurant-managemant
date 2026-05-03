package com.work.restaurant.module.dish.service;

import com.work.restaurant.module.dish.entity.Category;
import java.util.List;

public interface CategoryService {

    /**
     * 获取所有菜品分类
     */
    List<Category> getAllCategories();

    /**
     * 根据ID获取分类名称
     */
    String getCategoryNameById(Long id);
}

