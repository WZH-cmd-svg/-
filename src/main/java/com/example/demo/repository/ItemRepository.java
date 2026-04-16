package com.example.demo.repository;

import com.example.demo.entity.Item;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 物品数据访问接口
 */
@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {

    /**
     * 分页查询物品（按创建时间倒序，排除已删除、已认领、已下架）
     */
    @Query("SELECT i FROM Item i WHERE (i.isDeleted = 0 OR i.isDeleted IS NULL) AND (i.status = 'PENDING' OR i.status = 'PUBLISHED' OR i.status = 'LOST' OR i.status = 'FOUND') ORDER BY i.createdTime DESC")
    Page<Item> findAllByOrderByCreatedTimeDesc(Pageable pageable);

    /**
     * 根据发布者 ID 查询物品（排除已删除）
     */
    @Query("SELECT i FROM Item i WHERE i.publisherId = :publisherId AND (i.isDeleted = 0 OR i.isDeleted IS NULL) ORDER BY i.createdTime DESC")
    Page<Item> findByPublisherIdOrderByCreatedTimeDesc(@Param("publisherId") Long publisherId, Pageable pageable);
    
    /**
     * 根据发布者 ID 查询所有物品（不分页，排除已删除）
     */
    @Query("SELECT i FROM Item i WHERE i.publisherId = :publisherId AND (i.isDeleted = 0 OR i.isDeleted IS NULL)")
    List<Item> findAllByPublisherId(@Param("publisherId") Long publisherId);
    
    /**
     * 根据发布者 ID 和状态查询物品（排除已删除）
     */
    @Query("SELECT i FROM Item i WHERE i.publisherId = :publisherId AND i.status = :status AND (i.isDeleted = 0 OR i.isDeleted IS NULL) ORDER BY i.createdTime DESC")
    Page<Item> findByPublisherIdAndStatusOrderByCreatedTimeDesc(@Param("publisherId") Long publisherId, @Param("status") String status, Pageable pageable);

    /**
     * 根据类型查询物品（排除已删除、已认领、已下架）
     */
    @Query("SELECT i FROM Item i WHERE i.type = :type AND (i.isDeleted = 0 OR i.isDeleted IS NULL) AND (i.status = 'PENDING' OR i.status = 'PUBLISHED' OR i.status = 'LOST' OR i.status = 'FOUND') ORDER BY i.createdTime DESC")
    Page<Item> findByTypeOrderByCreatedTimeDesc(@Param("type") String type, Pageable pageable);

    /**
     * 根据状态查询物品（排除已删除）
     */
    @Query("SELECT i FROM Item i WHERE i.status = :status AND (i.isDeleted = 0 OR i.isDeleted IS NULL) ORDER BY i.createdTime DESC")
    Page<Item> findByStatusOrderByCreatedTimeDesc(@Param("status") String status, Pageable pageable);

    /**
     * 根据标题模糊查询（排除已删除、已认领、已下架）
     */
    @Query("SELECT i FROM Item i WHERE i.title LIKE %:keyword% AND (i.isDeleted = 0 OR i.isDeleted IS NULL) AND (i.status = 'PENDING' OR i.status = 'PUBLISHED' OR i.status = 'LOST' OR i.status = 'FOUND') ORDER BY i.createdTime DESC")
    Page<Item> findByTitleContainingOrderByCreatedTimeDesc(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 根据类别查询物品（排除已删除、已认领、已下架）
     */
    @Query("SELECT i FROM Item i WHERE i.categoryId = :categoryId AND (i.isDeleted = 0 OR i.isDeleted IS NULL) AND (i.status = 'PENDING' OR i.status = 'PUBLISHED' OR i.status = 'LOST' OR i.status = 'FOUND') ORDER BY i.createdTime DESC")
    Page<Item> findByCategoryIdOrderByCreatedTimeDesc(@Param("categoryId") Long categoryId, Pageable pageable);

    /**
     * 统计某用户的物品数量
     */
    long countByPublisherId(Long publisherId);
    
    /**
     * 统计某类别的物品数量
     */
    long countByCategoryId(Long categoryId);

    /**
     * 查询指定时间之前的物品
     */
    List<Item> findByCreatedTimeBefore(LocalDateTime time);
    
    /**
     * 增加浏览次数（原生 SQL）
     */
    @Modifying
    @Query("update Item i set i.viewCount = i.viewCount + 1 where i.id = :id")
    void incrementViewCount(@Param("id") Long id);
    
    /**
     * 按关键词搜索物品（标题、描述，排除已删除、已认领、已下架）
     */
    @Query("SELECT i FROM Item i WHERE (i.title LIKE %:keyword% OR i.description LIKE %:keyword%) AND (i.isDeleted = 0 OR i.isDeleted IS NULL) AND (i.status = 'PENDING' OR i.status = 'PUBLISHED' OR i.status = 'LOST' OR i.status = 'FOUND')")
    Page<Item> findByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 按类型查询（带分页，无排序，排除已删除、已认领、已下架）
     */
    @Query("SELECT i FROM Item i WHERE i.type = :type AND (i.isDeleted = 0 OR i.isDeleted IS NULL) AND (i.status = 'PENDING' OR i.status = 'PUBLISHED' OR i.status = 'LOST' OR i.status = 'FOUND')")
    Page<Item> findByType(@Param("type") String type, Pageable pageable);
    
    /**
     * 按状态查询（带分页，无排序，排除已删除）
     */
    @Query("SELECT i FROM Item i WHERE i.status = :status AND (i.isDeleted = 0 OR i.isDeleted IS NULL)")
    Page<Item> findByStatus(@Param("status") String status, Pageable pageable);
    
    /**
     * 统计每个类别的物品数量
     */
    @Query("SELECT i.categoryId, c.name, COUNT(i) FROM Item i LEFT JOIN Category c ON i.categoryId = c.id GROUP BY i.categoryId, c.name")
    List<Object[]> countGroupByCategory();
    
    /**
     * 统计指定时间之后创建的物品数
     */
    long countByCreatedTimeAfter(LocalDateTime time);
    
    /**
     * 统计指定时间范围内创建的物品数
     */
    long countByCreatedTimeBetween(LocalDateTime start, LocalDateTime end);
    
    /**
     * 根据类型统计数量
     */
    long countByType(String type);
    
    /**
     * 根据状态统计数量
     */
    long countByStatus(String status);
    
    /**
     * 按浏览次数倒序查询（排除已删除、已认领、已下架）
     */
    @Query("SELECT i FROM Item i WHERE (i.isDeleted = 0 OR i.isDeleted IS NULL) AND (i.status = 'PENDING' OR i.status = 'PUBLISHED' OR i.status = 'LOST' OR i.status = 'FOUND') ORDER BY i.viewCount DESC")
    Page<Item> findTopByOrderByViewCountDesc(Pageable pageable);

    Slice<Item> findAllByOrderByViewCountDesc(PageRequest of);
}
