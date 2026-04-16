package com.example.demo.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 认领记录实体类
 */
@Entity
@Table(name = "claims")
@Data
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 物品 ID
     */
    @Column(name = "item_id", nullable = false)
    private Long itemId;

    /**
     * 认领者 ID
     */
    @Column(name = "claimant_id", nullable = false)
    private Long claimantId;

    /**
     * 发布者 ID
     */
    @Column(name = "publisher_id", nullable = false)
    private Long publisherId;

    /**
     * 认领理由
     */
    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    /**
     * 证明材料图片 URLs，逗号分隔
     */
    @Column(name = "proof_images", columnDefinition = "TEXT")
    private String proofImages;

    /**
     * 状态：PENDING/APPROVED/REJECTED/COMPLETED
     */
    @Column(name = "status", length = 20)
    private String status = "PENDING";

    /**
     * 回复消息
     */
    @Column(name = "response_message", columnDefinition = "TEXT")
    private String responseMessage;

    /**
     * 审核人 ID
     */
    @Column(name = "reviewer_id")
    private Long reviewerId;

    /**
     * 审核时间
     */
    @Column(name = "review_time")
    private LocalDateTime reviewTime;

    /**
     * 完成时间
     */
    @Column(name = "complete_time")
    private LocalDateTime completeTime;

    /**
     * 联系电话
     */
    @Column(name = "contact_phone", length = 20)
    private String contactPhone;

    /**
     * 认领者评分
     */
    @Column(name = "rating_claimant")
    private Integer ratingClaimant;

    /**
     * 发布者评分
     */
    @Column(name = "rating_publisher")
    private Integer ratingPublisher;

    /**
     * 认领者评价
     */
    @Column(name = "comment_claimant", columnDefinition = "TEXT")
    private String commentClaimant;

    /**
     * 发布者评价
     */
    @Column(name = "comment_publisher", columnDefinition = "TEXT")
    private String commentPublisher;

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
