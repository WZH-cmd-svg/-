package com.example.demo.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 物品实体类
 */
@Entity
@Table(name = "items",
    indexes = {
        @Index(name = "idx_category_id", columnList = "category_id"),
        @Index(name = "idx_type", columnList = "type"),
        @Index(name = "idx_status", columnList = "status"),
        @Index(name = "idx_publisher_id", columnList = "publisher_id"),
        @Index(name = "idx_location", columnList = "location"),
        @Index(name = "idx_created_time", columnList = "created_time DESC"),
        @Index(name = "idx_view_count", columnList = "view_count DESC")
    })
@Data
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 物品标题
     */
    @Column(name = "title", nullable = false, length = 200)
    private String title;

    /**
     * 物品描述
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * 类别 ID
     */
    @Column(name = "category_id")
    private Long categoryId;

    /**
     * 类型：LOST(失物)/FOUND(招领)
     */
    @Column(name = "type", nullable = false, length = 20)
    private String type;

    /**
     * 地点
     */
    @Column(name = "location", length = 200)
    private String location;

    /**
     * 丢失/拾取时间
     */
    @Column(name = "lost_time")
    private LocalDateTime lostTime;

    /**
     * 状态：PENDING/CLAIMED/EXPIRED
     */
    @Column(name = "status", length = 20)
    private String status = "PENDING";

    /**
     * 发布者 ID
     */
    @Column(name = "publisher_id", nullable = false)
    private Long publisherId;

    /**
     * 联系人
     */
    @Column(name = "contact_name", length = 100)
    private String contactName;

    /**
     * 联系电话
     */
    @Column(name = "contact_phone", length = 20)
    private String contactPhone;

    /**
     * 联系 QQ
     */
    @Column(name = "contact_qq", length = 20)
    private String contactQq;

    /**
     * 浏览次数
     */
    @Column(name = "view_count")
    private Integer viewCount = 0;

    /**
     * 是否紧急
     */
    @Column(name = "is_urgent")
    private Integer isUrgent = 0;

    /**
     * 创建时间
     */
    @Column(name = "created_time", updatable = false)
    @CreationTimestamp
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @Column(name = "updated_time")
    @UpdateTimestamp
    private LocalDateTime updatedTime;

    /**
     * 是否已删除（软删除）
     */
    @Column(name = "is_deleted")
    private Integer isDeleted = 0;
}
