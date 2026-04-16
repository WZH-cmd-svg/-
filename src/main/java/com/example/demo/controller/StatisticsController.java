package com.example.demo.controller;

import com.example.demo.dto.Result;
import com.example.demo.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 统计控制器
 */
@Slf4j
@RestController
@RequestMapping("/admin/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {
    
    private final StatisticsService statisticsService;
    
    /**
     * 获取数据概览
     */
    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview() {
        try {
            Map<String, Object> overview = statisticsService.getOverview();
            return Result.success(overview);
        } catch (Exception e) {
            log.error("获取数据概览失败", e);
            return Result.error(500, "获取失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取用户增长趋势
     */
    @GetMapping("/user-trend")
    public Result<List<Map<String, Object>>> getUserTrend(
            @RequestParam(defaultValue = "7") int days) {
        try {
            List<Map<String, Object>> trend = statisticsService.getUserGrowthTrend(days);
            return Result.success(trend);
        } catch (Exception e) {
            log.error("获取用户增长趋势失败", e);
            return Result.error(500, "获取失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取物品发布趋势
     */
    @GetMapping("/item-trend")
    public Result<List<Map<String, Object>>> getItemTrend(
            @RequestParam(defaultValue = "7") int days) {
        try {
            List<Map<String, Object>> trend = statisticsService.getItemPublishTrend(days);
            return Result.success(trend);
        } catch (Exception e) {
            log.error("获取物品发布趋势失败", e);
            return Result.error(500, "获取失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取类别统计
     */
    @GetMapping("/category-stats")
    public Result<List<Map<String, Object>>> getCategoryStats() {
        try {
            List<Map<String, Object>> stats = statisticsService.getCategoryStatistics();
            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取类别统计失败", e);
            return Result.error(500, "获取失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取类型统计
     */
    @GetMapping("/type-stats")
    public Result<Map<String, Object>> getTypeStats() {
        try {
            Map<String, Object> stats = statisticsService.getTypeStatistics();
            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取类型统计失败", e);
            return Result.error(500, "获取失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取活跃用户
     */
    @GetMapping("/active-users")
    public Result<List<Map<String, Object>>> getActiveUsers(
            @RequestParam(defaultValue = "10") int limit) {
        try {
            List<Map<String, Object>> users = statisticsService.getActiveUsers(limit);
            return Result.success(users);
        } catch (Exception e) {
            log.error("获取活跃用户失败", e);
            return Result.error(500, "获取失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取高频丢失物品
     */
    @GetMapping("/top-lost-items")
    public Result<List<Map<String, Object>>> getTopLostItems(
            @RequestParam(defaultValue = "10") int limit) {
        try {
            List<Map<String, Object>> items = statisticsService.getTopLostItems(limit);
            return Result.success(items);
        } catch (Exception e) {
            log.error("获取高频丢失物品失败", e);
            return Result.error(500, "获取失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取趋势数据
     */
    @GetMapping("/trend")
    public Result<Map<String, Object>> getTrend(
            @RequestParam(defaultValue = "7") int days) {
        try {
            Map<String, Object> trend = statisticsService.getTrendData(days);
            return Result.success(trend);
        } catch (Exception e) {
            log.error("获取趋势数据失败", e);
            return Result.error(500, "获取失败：" + e.getMessage());
        }
    }
}
