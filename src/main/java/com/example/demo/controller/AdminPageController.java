package com.example.demo.controller;

import com.example.demo.annotation.RequireRole;
import com.example.demo.dto.Result;
import com.example.demo.entity.User;
import com.example.demo.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 后台管理页面控制器
 */
@Slf4j
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminPageController {

    private final StatisticsService statisticsService;

    /**
     * 后台首页
     */
    @RequireRole(User.Role.ADMIN)
    @GetMapping("")
    public String index(Model model) {
        model.addAttribute("pageTitle", "Dashboard");
        model.addAttribute("activeMenu", "dashboard");
        return "admin/index";
    }

    /**
     * 用户管理页面
     */
    @RequireRole(User.Role.ADMIN)
    @GetMapping("/users")
    public String userManagement(Model model) {
        model.addAttribute("pageTitle", "用户管理 - 后台管理");
        model.addAttribute("activeMenu", "users");
        return "admin/user-management";
    }

    /**
     * 物品管理页面
     */
    @RequireRole(User.Role.ADMIN)
    @GetMapping("/item-management")
    public String itemManagement(Model model) {
        model.addAttribute("pageTitle", "物品管理 - 后台管理");
        model.addAttribute("activeMenu", "items");
        return "admin/item-management";
    }

    /**
     * 分类标签管理页面
     */
    @RequireRole(User.Role.ADMIN)
    @GetMapping("/categories")
    public String categoryManagement(Model model) {
        model.addAttribute("pageTitle", "分类标签管理 - 后台管理");
        model.addAttribute("activeMenu", "categories");
        return "admin/category-tag-management";
    }

    /**
     * 举报处理页面
     */
    @RequireRole(User.Role.ADMIN)
    @GetMapping("/reports")
    public String reportManagement(Model model) {
        model.addAttribute("pageTitle", "举报处理 - 后台管理");
        model.addAttribute("activeMenu", "reports");
        return "admin/report-management";
    }

    /**
     * 数据统计页面
     */
    @RequireRole(User.Role.ADMIN)
    @GetMapping("/statistics")
    public String statistics(Model model) {
        model.addAttribute("pageTitle", "数据统计 - 后台管理");
        model.addAttribute("activeMenu", "statistics");
        return "admin/statistics";
    }

    /**
     * 系统设置页面
     */
    @RequireRole(User.Role.ADMIN)
    @GetMapping("/settings")
    public String settings(Model model) {
        model.addAttribute("pageTitle", "系统设置 - 后台管理");
        model.addAttribute("activeMenu", "settings");
        return "admin/settings";
    }

    /**
     * 获取统计概览数据
     */
    @GetMapping("/statistics/overview")
    @ResponseBody
    public Result<?> getOverview() {
        try {
            Object data = statisticsService.getOverview();
            return Result.success(data);
        } catch (Exception e) {
            log.error("获取统计概览失败", e);
            return Result.error(500, "获取失败：" + e.getMessage());
        }
    }

    /**
     * 获取趋势数据
     */
    @GetMapping("/statistics/trend")
    @ResponseBody
    public Result<?> getTrendData(@RequestParam(defaultValue = "30") int days) {
        try {
            Object data = statisticsService.getTrendData(days);
            return Result.success(data);
        } catch (Exception e) {
            log.error("获取趋势数据失败", e);
            return Result.error(500, "获取失败：" + e.getMessage());
        }
    }

    /**
     * 获取分类统计数据
     */
    @GetMapping("/statistics/categories")
    @ResponseBody
    public Result<?> getCategoryStatistics() {
        try {
            Object data = statisticsService.getCategoryStatistics();
            return Result.success(data);
        } catch (Exception e) {
            log.error("获取分类统计数据失败", e);
            return Result.error(500, "获取失败：" + e.getMessage());
        }
    }

    /**
     * 获取类型统计数据
     */
    @GetMapping("/statistics/types")
    @ResponseBody
    public Result<?> getTypeStatistics() {
        try {
            Object data = statisticsService.getTypeStatistics();
            return Result.success(data);
        } catch (Exception e) {
            log.error("获取类型统计数据失败", e);
            return Result.error(500, "获取失败：" + e.getMessage());
        }
    }

    /**
     * 获取活跃用户排行
     */
    @GetMapping("/statistics/active-users")
    @ResponseBody
    public Result<?> getActiveUsers() {
        try {
            Object data = statisticsService.getActiveUsers(10);
            return Result.success(data);
        } catch (Exception e) {
            log.error("获取活跃用户排行失败", e);
            return Result.error(500, "获取失败：" + e.getMessage());
        }
    }

    /**
     * 获取高频丢失物品排行
     */
    @GetMapping("/statistics/top-lost-items")
    @ResponseBody
    public Result<?> getTopLostItems() {
        try {
            Object data = statisticsService.getTopLostItems(10);
            return Result.success(data);
        } catch (Exception e) {
            log.error("获取高频丢失物品排行失败", e);
            return Result.error(500, "获取失败：" + e.getMessage());
        }
    }
}
