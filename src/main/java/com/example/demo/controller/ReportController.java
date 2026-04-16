package com.example.demo.controller;

import com.example.demo.dto.Result;
import com.example.demo.entity.Report;
import com.example.demo.entity.User;
import com.example.demo.repository.ReportRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;

/**
 * 举报提交控制器
 */
@Slf4j
@RestController
@RequestMapping("/report/api")
@RequiredArgsConstructor
public class ReportController {
    
    private final ReportRepository reportRepository;
    
    /**
     * 提交举报
     */
    @PostMapping("/submit")
    public Result<Report> submitReport(
            @RequestParam Long itemId,
            @RequestParam String reportType,
            @RequestParam String reason,
            HttpSession session) {
        try {
            // 从 Session 获取当前用户
            User currentUser = (User) session.getAttribute("currentUser");
            if (currentUser == null) {
                return Result.error(401, "请先登录");
            }
            
            // 检查是否已举报过
            if (reportRepository.existsByItemIdAndReporterId(itemId, currentUser.getId())) {
                return Result.error(400, "您已对该物品提交过举报");
            }
            
            // 创建举报记录
            Report report = new Report();
            report.setItemId(itemId);
            report.setReporterId(currentUser.getId());
            // TODO: 获取被举报用户 ID（从物品信息中获取）
            report.setReportedUserId(1L);
            report.setReportType(reportType);
            report.setReason(reason);
            report.setStatus("PENDING");
            
            Report savedReport = reportRepository.save(report);
            log.info("✓ 举报已提交，ID: {}", savedReport.getId());
            
            return Result.success(savedReport);
            
        } catch (Exception e) {
            log.error("提交举报失败", e);
            return Result.error(500, "提交失败：" + e.getMessage());
        }
    }
}
