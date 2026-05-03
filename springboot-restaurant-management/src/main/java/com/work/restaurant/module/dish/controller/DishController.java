package com.work.restaurant.module.dish.controller;

import com.work.restaurant.module.dish.entity.Dish;
import com.work.restaurant.module.dish.service.DishService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

/**
 * 菜品管理接口（仅店长可访问，需结合JWT权限控制）
 */
@RestController
@RequestMapping("/dish")
public class DishController {

    private final DishService dishService;

    public DishController(DishService dishService) {
        this.dishService = dishService;
    }

    /**
     * 新增菜品
     * @param dish 菜品信息
     * @param file 菜品图片
     * @param categoryId 店长ID（实际项目中从JWT令牌中解析）
     */
    @PostMapping("/add")
    public ResponseEntity<String> addDish(Dish dish,
                                          @RequestParam(value = "file", required = false) MultipartFile file,
                                          @RequestParam("categoryId") Long categoryId) {
        try {
            dishService.addDish(dish, file, categoryId);
            return new ResponseEntity<>("菜品新增成功", HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("菜品新增失败：" + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 删除菜品
     */
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteDish(@PathVariable Long id) {
        try {
            dishService.deleteDish(id);
            return new ResponseEntity<>("菜品删除成功", HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("菜品删除失败：" + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 修改菜品
     */
    @PutMapping("/update")
    public ResponseEntity<String> updateDish(Dish dish,
                                             @RequestParam(value = "file", required = false) MultipartFile file,
                                             @RequestParam("managerId") Long managerId) {
        try {
            dishService.updateDish(dish, file, managerId);
            return new ResponseEntity<>("菜品修改成功", HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("菜品修改失败：" + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 根据ID查询菜品
     */
    @GetMapping("/{id}")
    public ResponseEntity<Dish> getDishById(@PathVariable Long id) {
        Dish dish = dishService.getDishById(id);
        if (dish != null) {
            return new ResponseEntity<>(dish, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * 查询所有菜品
     */
    @GetMapping("/list")
    public ResponseEntity<List<Dish>> getAllDish() {
        List<Dish> dishList = dishService.getAllDish();
        return new ResponseEntity<>(dishList, HttpStatus.OK);
    }
}
