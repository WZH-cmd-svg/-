package com.example.demo.service;

import com.example.demo.dto.PageResult;
import com.example.demo.entity.Item;
import com.example.demo.entity.Report;
import com.example.demo.repository.ItemRepository;
import com.example.demo.repository.ReportRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 举报处理服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminReportService {
    
    private final ReportRepository reportRepository;
    private final ItemRepository itemRepository;
    
    /**
     * 获取举报列表
     */
    public PageResult<Report> getReportList(int page, int size, String status) {
        try {
            // 确保 page 不小于 1
            int validPage = Math.max(0, page - 1);
            PageRequest pageRequest = PageRequest.of(
                validPage, 
                size, 
                Sort.by(Sort.Direction.DESC, "createdTime")
            );
            
            Page<Report> reportPage;
            
            if (status != null && !status.isEmpty() && !"all".equals(status)) {
                reportPage = reportRepository.findByStatusOrderByCreatedTimeDesc(status, pageRequest);
            } else {
                reportPage = reportRepository.findAll(pageRequest);
            }
            
            PageResult<Report> result = new PageResult<>(
                reportPage.getNumber() + 1,
                reportPage.getSize(),
                reportPage.getTotalElements(),
                reportPage.getContent()
            );
            
            log.info("获取举报列表成功，总数：{}", result.getTotal());
            return result;
            
        } catch (Exception e) {
            log.error("获取举报列表失败", e);
            throw new RuntimeException("获取失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 获取举报详情
     */
    public Map<String, Object> getReportDetail(Long reportId) {
        try {
            Report report = reportRepository.findById(reportId)
                    .orElseThrow(() -> new RuntimeException("举报记录不存在"));
            
            Map<String, Object> result = new HashMap<>();
            result.put("report", report);
            
            // 获取物品信息
            Item item = itemRepository.findById(report.getItemId()).orElse(null);
            result.put("item", item);
            
            log.info("获取举报详情成功，ID: {}", reportId);
            return result;
            
        } catch (Exception e) {
            log.error("获取举报详情失败", e);
            throw new RuntimeException("获取失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 处理举报
     */
    @Transactional(rollbackFor = Exception.class)
    public Report processReport(Long reportId, Long handlerId, String handleResult, String action) {
        try {
            Report report = reportRepository.findById(reportId)
                    .orElseThrow(() -> new RuntimeException("举报记录不存在"));
            
            // 更新处理信息
            report.setHandlerId(handlerId);
            report.setHandleResult(handleResult);
            report.setHandleTime(LocalDateTime.now());
            report.setStatus("RESOLVED");
            
            // 根据处理结果执行相应操作
            if ("remove".equals(action)) {
                // 下架物品
                Item item = itemRepository.findById(report.getItemId())
                        .orElseThrow(() -> new RuntimeException("物品不存在"));
                item.setStatus("HIDDEN");
                itemRepository.save(item);
                log.info("✓ 物品已下架，ID: {}", report.getItemId());
            } else if ("restore".equals(action)) {
                // 恢复物品
                Item item = itemRepository.findById(report.getItemId())
                        .orElseThrow(() -> new RuntimeException("物品不存在"));
                item.setStatus("PUBLISHED");
                itemRepository.save(item);
                log.info("✓ 物品已恢复，ID: {}", report.getItemId());
            } else if ("warning".equals(action)) {
                // 警告用户（暂不实现具体逻辑）
                log.info("✓ 已对用户发出警告");
            }
            
            Report savedReport = reportRepository.save(report);
            log.info("✓ 举报已处理，ID: {}", reportId);
            
            return savedReport;
            
        } catch (Exception e) {
            log.error("处理举报失败", e);
            throw new RuntimeException("处理失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 统计举报数据
     */
    public Map<String, Object> getReportStatistics() {
        try {
            Map<String, Object> stats = new HashMap<>();
            
            long total = reportRepository.count();
            long pending = reportRepository.countByStatus("PENDING");
            long processing = reportRepository.countByStatus("PROCESSING");
            long resolved = reportRepository.countByStatus("RESOLVED");
            long rejected = reportRepository.countByStatus("REJECTED");
            
            stats.put("total", total);
            stats.put("pending", pending);
            stats.put("processing", processing);
            stats.put("resolved", resolved);
            stats.put("rejected", rejected);
            
            if (total > 0) {
                stats.put("resolutionRate", Math.round((double) resolved / total * 100) + "%");
            } else {
                stats.put("resolutionRate", "0%");
            }
            
            log.info("获取举报统计成功");
            return stats;
            
        } catch (Exception e) {
            log.error("获取举报统计失败", e);
            throw new RuntimeException("获取失败：" + e.getMessage(), e);
        }
    }
}
