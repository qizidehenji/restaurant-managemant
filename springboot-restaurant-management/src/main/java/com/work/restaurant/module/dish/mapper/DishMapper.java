package com.work.restaurant.module.dish.mapper;

import com.work.restaurant.module.dish.entity.Dish;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface DishMapper {
    // 仅保留方法定义，SQL逻辑移到XML中
    int insertDish(Dish dish);
    int deleteDishById(Long id);
    int updateDish(Dish dish);
    Dish selectDishById(Long id);
    List<Dish> selectAllDish();
    // 新增按分类查询
    List<Dish> selectDishByCategoryId(Long categoryId);
    // Mapper接口
    Dish getDishByName(String dishName);
}
