package com.work.restaurant.module.dish.mapper;

import com.work.restaurant.module.dish.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface CategoryMapper {
    int insertCategory(Category category);
    int deleteCategoryById(Long id);
    int updateCategory(Category category);
    List<Category> selectAllCategory();
}
