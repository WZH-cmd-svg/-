package com.example.demo.repository;

import com.example.demo.entity.Tag;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 标签数据访问接口
 */
@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {

    /**
     * 根据标签名查找
     */
    Optional<Tag> findByName(String name);

    /**
     * 根据标签名查找（返回 null 如果不存在）
     */
    default Tag findByNameOrNull(String name) {
        return findByName(name).orElse(null);
    }

    /**
     * 检查标签名是否存在
     */
    boolean existsByName(String name);

    /**
     * 查询热门标签（按使用次数降序）
     */
    List<Tag> findByIsHotOrderByUsageCountDesc(Integer isHot, Pageable pageable);

    /**
     * 查询所有标签（按使用次数降序）
     */
    @Query("SELECT t FROM Tag t ORDER BY t.usageCount DESC")
    List<Tag> findAllOrderByUsageCountDesc(Pageable pageable);
}
