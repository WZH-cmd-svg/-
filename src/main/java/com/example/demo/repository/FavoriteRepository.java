package com.example.demo.repository;

import com.example.demo.entity.Favorite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 收藏数据访问接口
 */
@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    
    /**
     * 根据用户 ID 和物品 ID 查找收藏
     */
    Optional<Favorite> findByUserIdAndItemId(Long userId, Long itemId);
    
    /**
     * 分页查询用户的收藏列表
     */
    Page<Favorite> findByUserId(Long userId, Pageable pageable);
    
    /**
     * 统计用户收藏数量
     */
    long countByUserId(Long userId);
    
    /**
     * 检查用户是否已收藏某物品
     */
    boolean existsByUserIdAndItemId(Long userId, Long itemId);
}
