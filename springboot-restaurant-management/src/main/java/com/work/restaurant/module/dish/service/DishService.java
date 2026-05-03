package com.work.restaurant.module.dish.service;

import com.work.restaurant.module.dish.entity.Dish;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface DishService {

    /**
     * 新增菜品（含图片上传）
     */
    void addDish(Dish dish, MultipartFile file, Long categoryId);

    /**
     * 删除菜品（含OSS图片删除）
     */
    void deleteDish(Long id);

    /**
     * 修改菜品（支持图片更新）
     */
    void updateDish(Dish dish, MultipartFile file, Long managerId);

    /**
     * 根据ID查询菜品
     */
    Dish getDishById(Long id);

    /**
     * 查询所有菜品
     */
    List<Dish> getAllDish();
}
