package com.example.demo.controller;

import com.example.demo.annotation.RequireRole;
import com.example.demo.dto.PageResult;
import com.example.demo.dto.Result;
import com.example.demo.entity.Report;
import com.example.demo.entity.User;
import com.example.demo.service.AdminReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 举报处理控制器
 */
@Slf4j
@RestController
@RequestMapping("/admin/api/report")
@RequiredArgsConstructor
public class AdminReportController {
    
    private final AdminReportService adminReportService;
    
    /**
     * 获取举报列表
     */
    @RequireRole(User.Role.ADMIN)
    @GetMapping("/list")
    public Result<PageResult<Report>> getReportList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {
        try {
            PageResult<Report> result = adminReportService.getReportList(page, size, status);
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取举报列表失败", e);
            return Result.error(500, "获取失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取举报详情
     */
    @RequireRole(User.Role.ADMIN)
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getReportDetail(@PathVariable Long id) {
        try {
            Map<String, Object> detail = adminReportService.getReportDetail(id);
            return Result.success(detail);
        } catch (Exception e) {
            log.error("获取举报详情失败", e);
            return Result.error(500, "获取失败：" + e.getMessage());
        }
    }
    
    /**
     * 处理举报
     */
    @RequireRole(User.Role.ADMIN)
    @PostMapping("/{id}/process")
    public Result<Report> processReport(
            @PathVariable Long id,
            @RequestParam Long handlerId,
            @RequestParam String handleResult,
            @RequestParam(required = false) String action) {
        try {
            Report report = adminReportService.processReport(id, handlerId, handleResult, action);
            return Result.success(report);
        } catch (Exception e) {
            log.error("处理举报失败", e);
            return Result.error(500, "处理失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取举报统计
     */
    @RequireRole(User.Role.ADMIN)
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getReportStatistics() {
        try {
            Map<String, Object> stats = adminReportService.getReportStatistics();
            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取举报统计失败", e);
            return Result.error(500, "获取失败：" + e.getMessage());
        }
    }
}
