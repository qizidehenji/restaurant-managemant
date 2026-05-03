package com.work.restaurant.module.dish.service.impl;

import com.work.restaurant.module.dish.entity.Dish;
import com.work.restaurant.module.dish.mapper.DishMapper;
import com.work.restaurant.module.dish.service.CategoryService;
import com.work.restaurant.module.dish.service.DishService;
import com.work.restaurant.util.OssUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class DishServiceImpl implements DishService {

    private final DishMapper dishMapper;
    private final OssUtil ossUtil;
    private final CategoryService categoryService;

    public DishServiceImpl(DishMapper dishMapper, OssUtil ossUtil, CategoryService categoryService) {
        this.dishMapper = dishMapper;
        this.ossUtil = ossUtil;
        this.categoryService = categoryService;
    }

    @Override
    @Transactional
    public void addDish(Dish dish, MultipartFile file, Long categoryId) {
        String customPath = "dish/category_" + categoryId;
        String imageUrl = ossUtil.uploadFile(file, customPath);
        dish.setImageUrl(imageUrl);
        dish.setCreateTime(LocalDateTime.now());
        dish.setUpdateTime(LocalDateTime.now());
        dish.setCreateBy(categoryId);
        dish.setUpdateBy(categoryId);
        dishMapper.insertDish(dish);
    }

    @Override
    @Transactional
    public void deleteDish(Long id) {
        Dish dish = dishMapper.selectDishById(id);
        if (dish != null) {
            ossUtil.deleteFile(dish.getImageUrl());
            dishMapper.deleteDishById(id);
        } else {
            throw new RuntimeException("菜品不存在，删除失败");
        }
    }

    @Override
    @Transactional
    public void updateDish(Dish dish, MultipartFile file, Long managerId) {
        Dish oldDish = dishMapper.selectDishById(dish.getId());
        if (oldDish == null) {
            throw new RuntimeException("菜品不存在，修改失败");
        }
        if (file != null && !file.isEmpty()) {
            String customPath = "dish/category_" + (dish.getCategoryId() != null ? dish.getCategoryId() : oldDish.getCategoryId());
            ossUtil.deleteFile(oldDish.getImageUrl());
            String newImageUrl = ossUtil.uploadFile(file, customPath);
            dish.setImageUrl(newImageUrl);
        } else {
            dish.setImageUrl(oldDish.getImageUrl());
        }
        dish.setUpdateTime(LocalDateTime.now());
        dish.setUpdateBy(managerId);
        dishMapper.updateDish(dish);
    }

    @Override
    public Dish getDishById(Long id) {
        Dish dish = dishMapper.selectDishById(id);
        if (dish != null && dish.getCategoryId() != null) {
            dish.setCategoryName(categoryService.getCategoryNameById(dish.getCategoryId()));
        }
        return dish;
    }

    @Override
    public List<Dish> getAllDish() {
        List<Dish> dishList = dishMapper.selectAllDish();
        for (Dish dish : dishList) {
            if (dish.getCategoryId() != null) {
                dish.setCategoryName(categoryService.getCategoryNameById(dish.getCategoryId()));
            }
        }
        return dishList;
    }
}
