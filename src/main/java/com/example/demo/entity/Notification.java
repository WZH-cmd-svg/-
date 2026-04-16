package com.example.demo.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 站内通知实体类
 */
@Entity
@Table(name = "notifications")
@Data
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 接收用户 ID
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * 发送用户 ID
     */
    @Column(name = "from_user_id")
    private Long fromUserId;

    /**
     * 通知标题
     */
    @Column(name = "title", nullable = false, length = 200)
    private String title;

    /**
     * 通知内容
     */
    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    /**
     * 类型：SYSTEM/MATCH/CLAIM/RATING
     */
    @Column(name = "type", length = 20)
    private String type = "SYSTEM";

    /**
     * 关联 ID(物品 ID 或认领 ID)
     */
    @Column(name = "related_id")
    private Long relatedId;

    /**
     * 是否已读：0 未读/1 已读
     */
    @Column(name = "is_read")
    private Integer isRead = 0;

    /**
     * 创建时间
     */
    @Column(name = "created_time", updatable = false)
    @CreationTimestamp
    private LocalDateTime createdTime;

    /**
     * 阅读时间
     */
    @Column(name = "read_time")
    private LocalDateTime readTime;
}
