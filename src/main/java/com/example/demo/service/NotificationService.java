package com.example.demo.service;

import com.example.demo.dto.PageResult;
import com.example.demo.entity.Notification;
import com.example.demo.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 通知服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {
    
    private final NotificationRepository notificationRepository;
    
    /**
     * 获取我的消息列表
     */
    public PageResult<Notification> getMyMessages(Long userId, int page, int size, String type, Integer isRead) {
        try {
            Page<Notification> notificationPage;
            
            if (type != null && !type.isEmpty()) {
                // 按类型查询
                if (isRead != null) {
                    notificationPage = notificationRepository.findByUserIdAndTypeAndIsReadOrderByCreatedTimeDesc(
                        userId, type, isRead,
                        PageRequest.of(page - 1, size)
                    );
                } else {
                    notificationPage = notificationRepository.findByUserIdAndTypeOrderByCreatedTimeDesc(
                        userId, type,
                        PageRequest.of(page - 1, size)
                    );
                }
            } else if (isRead != null) {
                // 按已读/未读查询
                notificationPage = notificationRepository.findByUserIdAndIsReadOrderByCreatedTimeDesc(
                    userId, isRead,
                    PageRequest.of(page - 1, size)
                );
            } else {
                // 查询全部
                notificationPage = notificationRepository.findByUserIdOrderByCreatedTimeDesc(
                    userId,
                    PageRequest.of(page - 1, size)
                );
            }
            
            PageResult<Notification> result = new PageResult<>(
                notificationPage.getNumber() + 1,
                notificationPage.getSize(),
                notificationPage.getTotalElements(),
                notificationPage.getContent()
            );
            
            log.info("获取用户消息列表成功，用户 ID: {}, 总数：{}", userId, result.getTotal());
            return result;
            
        } catch (Exception e) {
            log.error("获取消息列表失败", e);
            throw new RuntimeException("获取失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 标记消息为已读
     */
    @Transactional(rollbackFor = Exception.class)
    public void markAsRead(Long messageId, Long userId) {
        try {
            Notification notification = notificationRepository.findById(messageId)
                    .orElseThrow(() -> new RuntimeException("消息不存在"));
            
            if (!notification.getUserId().equals(userId)) {
                throw new RuntimeException("无权操作该消息");
            }
            
            notification.setIsRead(1);
            notification.setReadTime(java.time.LocalDateTime.now());
            notificationRepository.save(notification);
            
            log.info("✓ 消息已标记为已读，ID: {}", messageId);
            
        } catch (Exception e) {
            log.error("标记已读失败", e);
            throw new RuntimeException("操作失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 全部标记为已读
     */
    @Transactional(rollbackFor = Exception.class)
    public void markAllAsRead(Long userId) {
        try {
            notificationRepository.markAllAsRead(userId);
            log.info("✓ 用户所有消息已标记为已读，用户 ID: {}", userId);
            
        } catch (Exception e) {
            log.error("全部标记已读失败", e);
            throw new RuntimeException("操作失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 删除消息
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteMessage(Long messageId, Long userId) {
        try {
            Notification notification = notificationRepository.findById(messageId)
                    .orElseThrow(() -> new RuntimeException("消息不存在"));
            
            if (!notification.getUserId().equals(userId)) {
                throw new RuntimeException("无权删除该消息");
            }
            
            notificationRepository.delete(notification);
            log.info("✓ 消息已删除，ID: {}", messageId);
            
        } catch (Exception e) {
            log.error("删除消息失败", e);
            throw new RuntimeException("删除失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 获取未读消息数量
     */
    public int getUnreadCount(Long userId) {
        try {
            return (int) notificationRepository.countByUserIdAndIsRead(userId, 0);
            
        } catch (Exception e) {
            log.error("获取未读数量失败", e);
            return 0;
        }
    }
}
