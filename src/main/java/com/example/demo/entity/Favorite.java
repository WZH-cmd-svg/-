package com.example.demo.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 收藏实体类
 */
@Data
@Entity
@Table(name = "favorites", indexes = {
    @Index(name = "idx_user_item", columnList = "user_id, item_id"),
    @Index(name = "idx_user_id", columnList = "user_id"),
    @Index(name = "idx_item_id", columnList = "item_id")
})
public class Favorite {
    
    /**
     * 收藏 ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 用户 ID
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    /**
     * 物品 ID
     */
    @Column(name = "item_id", nullable = false)
    private Long itemId;
    
    /**
     * 收藏时间
     */
    @CreationTimestamp
    @Column(name = "created_time", nullable = false, updatable = false)
    private LocalDateTime createdTime;
}
