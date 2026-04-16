package com.example.demo.repository;

import com.example.demo.entity.ItemImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 物品图片数据访问接口
 */
@Repository
public interface ItemImageRepository extends JpaRepository<ItemImage, Long> {

    /**
     * 根据物品 ID 查询图片列表
     */
    List<ItemImage> findByItemIdOrderBySortOrder(Long itemId);
    
    /**
     * 根据物品 ID 列表批量查询图片 (解决 N+1 问题)
     */
    List<ItemImage> findByItemIdIn(List<Long> itemIds);

    /**
     * 删除物品的所有图片
     */
    void deleteByItemId(Long itemId);
}
