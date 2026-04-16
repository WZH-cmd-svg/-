package com.example.demo.controller;

import com.example.demo.dto.Result;
import com.example.demo.entity.Category;
import com.example.demo.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 物品类别控制器
 * 
 * @author Senior Full Stack Developer
 * @version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/category/api")
@RequiredArgsConstructor
public class CategoryController {
    
    private final CategoryService categoryService;
    
    /**
     * 获取所有一级类别
     */
    @GetMapping("/list")
    public Result<List<Category>> getCategories() {
        List<Category> categories = categoryService.getAllTopLevelCategories();
        log.info("获取类别列表，共 {} 个", categories.size());
        return Result.success(categories);
    }
    
    /**
     * 获取所有类别（树形结构）
     */
    @GetMapping("/all")
    public Result<List<Category>> getAllCategories() {
        List<Category> categories = categoryService.getAllCategoriesTree();
        log.info("获取所有类别，共 {} 个", categories.size());
        return Result.success(categories);
    }
    
    /**
     * 根据父 ID 获取子类别
     */
    @GetMapping("/children/{parentId}")
    public Result<List<Category>> getChildCategories(@PathVariable Long parentId) {
        List<Category> categories = categoryService.getChildCategories(parentId);
        log.info("获取父类别 {} 的子类别，共 {} 个", parentId, categories.size());
        return Result.success(categories);
    }
    
    /**
     * 添加类别
     */
    @PostMapping("/add")
    public Result<Category> addCategory(@RequestBody Category category) {
        try {
            Category newCategory = categoryService.addCategory(category);
            log.info("添加类别成功：{}", newCategory.getName());
            return Result.success(newCategory);
        } catch (Exception e) {
            log.error("添加类别失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新类别
     */
    @PutMapping("/update/{id}")
    public Result<Category> updateCategory(@PathVariable Long id, 
                                           @RequestBody Category category) {
        try {
            Category updatedCategory = categoryService.updateCategory(id, category);
            log.info("更新类别成功：{}", updatedCategory.getName());
            return Result.success(updatedCategory);
        } catch (Exception e) {
            log.error("更新类别失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 删除类别
     */
    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        try {
            categoryService.deleteCategory(id);
            log.info("删除类别成功：{}", id);
            return Result.success(null);
        } catch (Exception e) {
            log.error("删除类别失败", e);
            return Result.error(e.getMessage());
        }
    }
}
