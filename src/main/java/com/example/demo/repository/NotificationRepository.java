package com.example.demo.repository;

import com.example.demo.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 站内通知数据访问接口
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    /**
     * 查询用户的通知（按时间倒序）
     */
    Page<Notification> findByUserIdOrderByCreatedTimeDesc(Long userId, Pageable pageable);
    
    /**
     * 根据类型查询用户通知
     */
    Page<Notification> findByUserIdAndTypeOrderByCreatedTimeDesc(Long userId, String type, Pageable pageable);
    
    /**
     * 根据已读状态查询用户通知
     */
    Page<Notification> findByUserIdAndIsReadOrderByCreatedTimeDesc(Long userId, Integer isRead, Pageable pageable);
    
    /**
     * 根据类型和已读状态查询用户通知
     */
    Page<Notification> findByUserIdAndTypeAndIsReadOrderByCreatedTimeDesc(Long userId, String type, Integer isRead, Pageable pageable);

    /**
     * 查询用户的未读通知
     */
    List<Notification> findByUserIdAndIsReadOrderByCreatedTimeDesc(Long userId, Integer isRead);

    /**
     * 统计用户的未读通知数量
     */
    long countByUserIdAndIsRead(Long userId, Integer isRead);
    
    /**
     * 将用户的所有消息标记为已读
     */
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = 1 WHERE n.userId = :userId AND n.isRead = 0")
    void markAllAsRead(@Param("userId") Long userId);

    /**
     * 查询用户的所有通知
     */
    void deleteByUserId(Long userId);
    
    /**
     * 根据用户ID、关联ID和类型查询通知（用于防重复）
     */
    List<Notification> findByUserIdAndRelatedIdAndType(Long userId, Long relatedId, String type);
}
