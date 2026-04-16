package com.example.demo.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 举报记录实体类
 */
@Entity
@Table(name = "reports")
@Data
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 物品 ID
     */
    @Column(name = "item_id", nullable = false)
    private Long itemId;

    /**
     * 举报者 ID
     */
    @Column(name = "reporter_id", nullable = false)
    private Long reporterId;

    /**
     * 被举报用户 ID
     */
    @Column(name = "reported_user_id", nullable = false)
    private Long reportedUserId;

    /**
     * 举报类型：FALSE_INFO/DUPLICATE/VIOLATION/OTHER
     */
    @Column(name = "report_type", nullable = false, length = 20)
    private String reportType;

    /**
     * 举报理由
     */
    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    /**
     * 状态：PENDING/PROCESSING/RESOLVED/REJECTED
     */
    @Column(name = "status", length = 20)
    private String status = "PENDING";

    /**
     * 处理人 ID
     */
    @Column(name = "handler_id")
    private Long handlerId;

    /**
     * 处理结果
     */
    @Column(name = "handle_result", columnDefinition = "TEXT")
    private String handleResult;

    /**
     * 处理时间
     */
    @Column(name = "handle_time")
    private LocalDateTime handleTime;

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
}
