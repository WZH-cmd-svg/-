package com.example.demo.controller;

import com.example.demo.annotation.RequireRole;
import com.example.demo.dto.PageResult;
import com.example.demo.dto.Result;
import com.example.demo.entity.User;
import com.example.demo.service.AdminUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 管理员用户管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/admin/api/user")
@RequiredArgsConstructor
public class AdminUserController {
    
    private final AdminUserService adminUserService;
    
    /**
     * 获取用户列表
     */
    @RequireRole(User.Role.ADMIN)
    @GetMapping("/list")
    public Result<PageResult<User>> getUserList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String role) {
        try {
            PageResult<User> result = adminUserService.getUserList(page, size, keyword, status, role);
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取用户列表失败", e);
            return Result.error(500, "获取失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取用户详情
     */
    @RequireRole(User.Role.ADMIN)
    @GetMapping("/{id}")
    public Result<User> getUserDetail(@PathVariable Long id) {
        try {
            User user = adminUserService.getUserDetail(id);
            return Result.success(user);
        } catch (Exception e) {
            log.error("获取用户详情失败", e);
            return Result.error(500, "获取失败：" + e.getMessage());
        }
    }
    
    /**
     * 启用/禁用用户
     */
    @RequireRole(User.Role.ADMIN)
    @PostMapping("/{id}/toggle-status")
    public Result<User> toggleUserStatus(@PathVariable Long id) {
        try {
            User user = adminUserService.toggleUserStatus(id);
            return Result.success(user);
        } catch (Exception e) {
            log.error("切换用户状态失败", e);
            return Result.error(500, "操作失败：" + e.getMessage());
        }
    }
    
    /**
     * 重置用户密码
     */
    @RequireRole(User.Role.ADMIN)
    @PostMapping("/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable Long id) {
        try {
            adminUserService.resetPassword(id);
            return Result.success(null);
        } catch (Exception e) {
            log.error("重置用户密码失败", e);
            return Result.error(500, "重置失败：" + e.getMessage());
        }
    }
    
    /**
     * 删除用户
     */
    @RequireRole(User.Role.ADMIN)
    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        try {
            adminUserService.deleteUser(id);
            return Result.success(null);
        } catch (Exception e) {
            log.error("删除用户失败", e);
            return Result.error(500, "删除失败：" + e.getMessage());
        }
    }
}
