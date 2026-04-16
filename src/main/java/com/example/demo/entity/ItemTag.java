package com.example.demo.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 物品标签关联实体类
 */
@Entity
@Table(name = "item_tags",
    indexes = {
        @Index(name = "idx_item_id", columnList = "item_id"),
        @Index(name = "idx_tag_id", columnList = "tag_id")
    },
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"item_id", "tag_id"})
    })
@Data
public class ItemTag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 物品 ID
     */
    @Column(name = "item_id", nullable = false)
    private Long itemId;

    /**
     * 标签 ID
     */
    @Column(name = "tag_id", nullable = false)
    private Long tagId;

    /**
     * 创建时间
     */
    @Column(name = "created_time", updatable = false)
    @CreationTimestamp
    private LocalDateTime createdTime;
}
