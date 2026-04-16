package com.example.demo.service;

import com.example.demo.repository.ClaimRepository;
import com.example.demo.repository.ItemRepository;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StatisticsService {
    
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final ClaimRepository claimRepository;
    
    /**
     * 获取数据概览
     */
    public Map<String, Object> getOverview() {
        try {
            Map<String, Object> result = new HashMap<>();
            
            // 总用户数
            long totalUsers = userRepository.count();
            result.put("totalUsers", totalUsers);
            
            // 总物品数
            long totalItems = itemRepository.count();
            result.put("totalItems", totalItems);
            
            // 总认领数
            long totalClaims = claimRepository.count();
            result.put("totalClaims", totalClaims);
            
            // 今日新增用户
            LocalDateTime todayStart = LocalDate.now().atStartOfDay();
            long todayUsers = countUsersAfter(todayStart);
            result.put("todayUsers", todayUsers);
            
            // 今日发布物品
            long todayItems = countItemsAfter(todayStart);
            result.put("todayItems", todayItems);
            
            // 今日认领
            long todayClaims = countClaimsAfter(todayStart);
            result.put("todayClaims", todayClaims);
            
            // 认领成功率
            double successRate = calculateClaimSuccessRate();
            result.put("claimSuccessRate", Math.round(successRate * 100) + "%");
            
            log.info("获取数据概览成功");
            return result;
            
        } catch (Exception e) {
            log.error("获取数据概览失败", e);
            throw new RuntimeException("获取失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 获取用户增长趋势（最近 days 天）
     */
    public List<Map<String, Object>> getUserGrowthTrend(int days) {
        try {
            List<Map<String, Object>> trend = new ArrayList<>();
            LocalDate endDate = LocalDate.now();
            LocalDate startDate = endDate.minusDays(days - 1);
            
            while (!startDate.isAfter(endDate)) {
                LocalDateTime dayStart = startDate.atStartOfDay();
                LocalDateTime dayEnd = dayStart.plusDays(1);
                
                long count = countUsersBetween(dayStart, dayEnd);
                Map<String, Object> data = new HashMap<>();
                data.put("date", startDate.toString());
                data.put("count", count);
                trend.add(data);
                
                startDate = startDate.plusDays(1);
            }
            
            log.info("获取用户增长趋势成功，天数：{}", days);
            return trend;
            
        } catch (Exception e) {
            log.error("获取用户增长趋势失败", e);
            throw new RuntimeException("获取失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 获取物品发布趋势
     */
    public List<Map<String, Object>> getItemPublishTrend(int days) {
        try {
            List<Map<String, Object>> trend = new ArrayList<>();
            LocalDate endDate = LocalDate.now();
            LocalDate startDate = endDate.minusDays(days - 1);
            
            while (!startDate.isAfter(endDate)) {
                LocalDateTime dayStart = startDate.atStartOfDay();
                LocalDateTime dayEnd = dayStart.plusDays(1);
                
                long count = countItemsBetween(dayStart, dayEnd);
                Map<String, Object> data = new HashMap<>();
                data.put("date", startDate.toString());
                data.put("count", count);
                trend.add(data);
                
                startDate = startDate.plusDays(1);
            }
            
            log.info("获取物品发布趋势成功，天数：{}", days);
            return trend;
            
        } catch (Exception e) {
            log.error("获取物品发布趋势失败", e);
            throw new RuntimeException("获取失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 获取类别统计
     */
    public List<Map<String, Object>> getCategoryStatistics() {
        try {
            List<Map<String, Object>> stats = new ArrayList<>();
            
            // 查询所有类别及其物品数量
            List<Object[]> results = itemRepository.countGroupByCategory();
            
            for (Object[] result : results) {
                Map<String, Object> stat = new HashMap<>();
                Long categoryId = (Long) result[0];
                String categoryName = result[1] != null ? (String) result[1] : "未分类";
                Long count = (Long) result[2];
                
                stat.put("categoryId", categoryId);
                stat.put("categoryName", categoryName);
                stat.put("count", count);
                stats.add(stat);
            }
            
            log.info("获取类别统计成功，类别数：{}", stats.size());
            return stats;
            
        } catch (Exception e) {
            log.error("获取类别统计失败", e);
            throw new RuntimeException("获取失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 计算认领成功率
     */
    private double calculateClaimSuccessRate() {
        long total = claimRepository.count();
        if (total == 0) {
            return 0.0;
        }
        
        // 查询状态为 COMPLETED 的数量
        long completed = claimRepository.countByStatus("COMPLETED");
        
        return (double) completed / total;
    }
    
    /**
     * 统计指定时间之后的用户数
     */
    private long countUsersAfter(LocalDateTime time) {
        try {
            // 使用 JPA 查询
            return userRepository.countByCreatedTimeAfter(time);
        } catch (Exception e) {
            log.error("统计用户数失败", e);
            return 0;
        }
    }
    
    /**
     * 统计指定时间范围内的用户数
     */
    private long countUsersBetween(LocalDateTime start, LocalDateTime end) {
        try {
            return userRepository.countByCreatedTimeBetween(start, end);
        } catch (Exception e) {
            log.error("统计用户数失败", e);
            return 0;
        }
    }
    
    /**
     * 统计指定时间之后的物品数
     */
    private long countItemsAfter(LocalDateTime time) {
        try {
            return itemRepository.countByCreatedTimeAfter(time);
        } catch (Exception e) {
            log.error("统计物品数失败", e);
            return 0;
        }
    }
    
    /**
     * 统计指定时间范围内的物品数
     */
    private long countItemsBetween(LocalDateTime start, LocalDateTime end) {
        try {
            return itemRepository.countByCreatedTimeBetween(start, end);
        } catch (Exception e) {
            log.error("统计物品数失败", e);
            return 0;
        }
    }
    
    /**
     * 统计指定时间之后的认领数
     */
    private long countClaimsAfter(LocalDateTime time) {
        try {
            return claimRepository.countByCreatedTimeAfter(time);
        } catch (Exception e) {
            log.error("统计认领数失败", e);
            return 0;
        }
    }
    
    /**
     * 统计指定时间范围内的认领数
     */
    private long countClaimsBetween(LocalDateTime start, LocalDateTime end) {
        try {
            return claimRepository.countByCreatedTimeBetween(start, end);
        } catch (Exception e) {
            log.error("统计认领数失败", e);
            return 0;
        }
    }
    
    /**
     * 获取趋势数据（综合）
     */
    public Map<String, Object> getTrendData(int days) {
        try {
            Map<String, Object> result = new HashMap<>();
            List<String> dates = new ArrayList<>();
            List<Long> newUsers = new ArrayList<>();
            List<Long> newItems = new ArrayList<>();
            List<Long> successClaims = new ArrayList<>();
            
            LocalDate endDate = LocalDate.now();
            LocalDate startDate = endDate.minusDays(days - 1);
            
            while (!startDate.isAfter(endDate)) {
                LocalDateTime dayStart = startDate.atStartOfDay();
                LocalDateTime dayEnd = dayStart.plusDays(1);
                String dateStr = startDate.toString();
                
                dates.add(dateStr);
                newUsers.add(countUsersBetween(dayStart, dayEnd));
                newItems.add(countItemsBetween(dayStart, dayEnd));
                // TODO: 需要实现统计每天成功认领数
                successClaims.add(0L);
                
                startDate = startDate.plusDays(1);
            }
            
            result.put("dates", dates);
            result.put("newUsers", newUsers);
            result.put("newItems", newItems);
            result.put("successClaims", successClaims);
            
            log.info("获取趋势数据成功，天数：{}", days);
            return result;
            
        } catch (Exception e) {
            log.error("获取趋势数据失败", e);
            throw new RuntimeException("获取失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 获取类型统计数据
     */
    public Map<String, Object> getTypeStatistics() {
        try {
            Map<String, Object> result = new HashMap<>();
            
            // 统计失物数量
            long lostCount = itemRepository.countByType("LOST");
            result.put("lost", lostCount);
            
            // 统计招领数量
            long foundCount = itemRepository.countByType("FOUND");
            result.put("found", foundCount);
            
            log.info("获取类型统计数据成功");
            return result;
            
        } catch (Exception e) {
            log.error("获取类型统计数据失败", e);
            throw new RuntimeException("获取失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 获取活跃用户排行
     */
    public List<Map<String, Object>> getActiveUsers(int limit) {
        try {
            List<Map<String, Object>> result = new ArrayList<>();
            
            // TODO: 需要从数据库查询活跃用户排行
            // 这里返回空列表，后续实现
            
            log.info("获取活跃用户排行成功");
            return result;
            
        } catch (Exception e) {
            log.error("获取活跃用户排行失败", e);
            throw new RuntimeException("获取失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 获取高频丢失物品排行
     */
    public List<Map<String, Object>> getTopLostItems(int limit) {
        try {
            List<Map<String, Object>> result = new ArrayList<>();
            
            // TODO: 需要从数据库查询高频丢失物品分类
            // 这里返回空列表，后续实现
            
            log.info("获取高频丢失物品排行成功");
            return result;
            
        } catch (Exception e) {
            log.error("获取高频丢失物品排行失败", e);
            throw new RuntimeException("获取失败：" + e.getMessage(), e);
        }
    }
}
