package com.example.demo.controller;

import com.example.demo.annotation.RequireRole;
import com.example.demo.dto.PageResult;
import com.example.demo.dto.Result;
import com.example.demo.entity.Item;
import com.example.demo.entity.User;
import com.example.demo.service.AdminItemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员物品管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/admin/api/item")
@RequiredArgsConstructor
public class AdminItemController {
    
    private final AdminItemService adminItemService;
    
    /**
     * 获取物品列表
     */
    @RequireRole(User.Role.ADMIN)
    @GetMapping("/list")
    public Result<PageResult<Item>> getItemList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status) {
        try {
            PageResult<Item> result = adminItemService.getItemList(page, size, keyword, type, status);
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取物品列表失败", e);
            return Result.error(500, "获取失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取物品详情
     */
    @RequireRole(User.Role.ADMIN)
    @GetMapping("/{id}")
    public Result<Item> getItemDetail(@PathVariable Long id) {
        try {
            Item item = adminItemService.getItemDetail(id);
            return Result.success(item);
        } catch (Exception e) {
            log.error("获取物品详情失败", e);
            return Result.error(500, "获取失败：" + e.getMessage());
        }
    }
    
    /**
     * 下架/恢复物品
     */
    @RequireRole(User.Role.ADMIN)
    @PostMapping("/{id}/toggle-status")
    public Result<Item> toggleItemStatus(@PathVariable Long id) {
        try {
            Item item = adminItemService.toggleItemStatus(id);
            return Result.success(item);
        } catch (Exception e) {
            log.error("切换物品状态失败", e);
            return Result.error(500, "操作失败：" + e.getMessage());
        }
    }
    
    /**
     * 删除物品
     */
    @RequireRole(User.Role.ADMIN)
    @DeleteMapping("/{id}")
    public Result<Void> deleteItem(@PathVariable Long id) {
        try {
            adminItemService.deleteItem(id);
            return Result.success(null);
        } catch (Exception e) {
            log.error("删除物品失败", e);
            return Result.error(500, "删除失败：" + e.getMessage());
        }
    }
}
