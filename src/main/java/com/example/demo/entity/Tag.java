package com.example.demo.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 标签实体类
 */
@Entity
@Table(name = "tags",
    indexes = {
        @Index(name = "idx_name", columnList = "name"),
        @Index(name = "idx_usage_count", columnList = "usage_count DESC")
    })
@Data
public class Tag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 标签名称
     */
    @Column(name = "name", unique = true, nullable = false, length = 50)
    private String name;

    /**
     * 使用次数
     */
    @Column(name = "usage_count")
    private Integer usageCount = 0;

    /**
     * 是否热门标签
     */
    @Column(name = "is_hot")
    private Integer isHot = 0;

    /**
     * 创建时间
     */
    @Column(name = "created_time", updatable = false)
    @CreationTimestamp
    private LocalDateTime createdTime;
}
