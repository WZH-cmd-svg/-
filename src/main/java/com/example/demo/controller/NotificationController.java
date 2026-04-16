package com.example.demo.controller;

import com.example.demo.dto.PageResult;
import com.example.demo.dto.Result;
import com.example.demo.entity.Notification;
import com.example.demo.entity.User;
import com.example.demo.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;

/**
 * 通知控制器
 */
@Slf4j
@RestController
@RequestMapping("/notification/api")
@RequiredArgsConstructor
public class NotificationController {
    
    private final NotificationService notificationService;
    
    /**
     * 获取我的消息列表
     */
    @GetMapping("/my-messages")
    public Result<PageResult<Notification>> getMyMessages(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer isRead,
            HttpSession session) {
        try {
            Long currentUserId = getCurrentUserId(session);
            if (currentUserId == null) {
                return Result.error(401, "请先登录");
            }
            
            PageResult<Notification> result = notificationService.getMyMessages(
                currentUserId, page, size, type, isRead);
            return Result.success(result);
            
        } catch (Exception e) {
            log.error("获取消息列表失败", e);
            return Result.error(500, "获取失败：" + e.getMessage());
        }
    }
    
    /**
     * 标记消息为已读
     */
    @PostMapping("/{id}/read")
    public Result<Void> markAsRead(@PathVariable Long id, HttpSession session) {
        try {
            Long currentUserId = getCurrentUserId(session);
            if (currentUserId == null) {
                return Result.error(401, "请先登录");
            }
            
            notificationService.markAsRead(id, currentUserId);
            return Result.success(null);
            
        } catch (Exception e) {
            log.error("标记已读失败", e);
            return Result.error(500, "操作失败：" + e.getMessage());
        }
    }
    
    /**
     * 全部标记为已读
     */
    @PostMapping("/read-all")
    public Result<Void> markAllAsRead(HttpSession session) {
        try {
            Long currentUserId = getCurrentUserId(session);
            if (currentUserId == null) {
                return Result.error(401, "请先登录");
            }
            
            notificationService.markAllAsRead(currentUserId);
            return Result.success(null);
            
        } catch (Exception e) {
            log.error("全部标记已读失败", e);
            return Result.error(500, "操作失败：" + e.getMessage());
        }
    }
    
    /**
     * 删除消息
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteMessage(@PathVariable Long id, HttpSession session) {
        try {
            Long currentUserId = getCurrentUserId(session);
            if (currentUserId == null) {
                return Result.error(401, "请先登录");
            }
            
            notificationService.deleteMessage(id, currentUserId);
            return Result.success(null);
            
        } catch (Exception e) {
            log.error("删除消息失败", e);
            return Result.error(500, "删除失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取未读消息数量
     */
    @GetMapping("/unread-count")
    public Result<Integer> getUnreadCount(HttpSession session) {
        try {
            Long currentUserId = getCurrentUserId(session);
            if (currentUserId == null) {
                return Result.error(401, "请先登录");
            }
            
            int count = notificationService.getUnreadCount(currentUserId);
            return Result.success(count);
            
        } catch (Exception e) {
            log.error("获取未读数量失败", e);
            return Result.error(500, "获取失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取当前登录用户 ID
     */
    private Long getCurrentUserId(HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        return currentUser != null ? currentUser.getId() : null;
    }
}
