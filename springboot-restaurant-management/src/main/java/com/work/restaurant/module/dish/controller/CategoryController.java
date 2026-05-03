package com.work.restaurant.module.dish.controller;

import com.work.restaurant.common.Result;
import com.work.restaurant.module.dish.entity.Category;
import com.work.restaurant.module.dish.service.CategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/category")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /**
     * 获取所有菜品分类列表
     */
    @GetMapping("/list")
    public ResponseEntity<Result<List<Category>>> getAllCategories() {
        List<Category> categories = categoryService.getAllCategories();
        return ResponseEntity.ok(Result.success(categories));
    }
}
