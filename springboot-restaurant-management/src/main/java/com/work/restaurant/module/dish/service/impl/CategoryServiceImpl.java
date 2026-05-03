package com.work.restaurant.module.dish.service.impl;

import com.work.restaurant.module.dish.entity.Category;
import com.work.restaurant.module.dish.mapper.CategoryMapper;
import com.work.restaurant.module.dish.service.CategoryService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;

    public CategoryServiceImpl(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    @Override
    public List<Category> getAllCategories() {
        return categoryMapper.selectAllCategory();
    }

    @Override
    public String getCategoryNameById(Long id) {
        if (id == null) {
            return null;
        }
        List<Category> categories = categoryMapper.selectAllCategory();
        for (Category category : categories) {
            if (category.getId().equals(id)) {
                return category.getName();
            }
        }
        return null;
    }
}

