package com.example.demo.repository;

import com.example.demo.entity.ItemTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 物品标签数据访问接口
 */
@Repository
public interface ItemTagRepository extends JpaRepository<ItemTag, Long> {
    
    /**
     * 根据物品 ID 查找所有标签关联
     */
    List<ItemTag> findByItemId(Long itemId);
    
    /**
     * 根据标签 ID 查找所有物品关联
     */
    List<ItemTag> findByTagId(Long tagId);
    
    /**
     * 删除物品的所有标签关联
     */
    void deleteByItemId(Long itemId);
    
    /**
     * 统计某标签被多少个物品使用
     */
    long countByTagId(Long tagId);
    
    /**
     * 更新标签 ID（用于合并标签）
     */
    @Modifying
    @Query("UPDATE ItemTag it SET it.tagId = :newTagId WHERE it.tagId = :oldTagId")
    void updateTagId(@Param("oldTagId") Long oldTagId, @Param("newTagId") Long newTagId);
}
