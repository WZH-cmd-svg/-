package com.example.demo.repository;

import com.example.demo.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 类别数据访问接口
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /**
     * 查询所有一级类别（按排序）
     */
    List<Category> findByParentIdOrderBySortOrder(Long parentId);

    /**
     * 查询所有类别（按排序）
     */
    List<Category> findAllByOrderBySortOrderAsc();
}
