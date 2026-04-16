package com.example.demo.repository;

import com.example.demo.entity.Report;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 举报记录数据访问接口
 */
@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {

    /**
     * 根据物品 ID 查询举报记录
     */
    List<Report> findByItemIdOrderByCreatedTimeDesc(Long itemId);

    /**
     * 根据举报者 ID 查询举报记录
     */
    Page<Report> findByReporterIdOrderByCreatedTimeDesc(Long reporterId, Pageable pageable);

    /**
     * 根据被举报用户 ID 查询举报记录
     */
    Page<Report> findByReportedUserIdOrderByCreatedTimeDesc(Long reportedUserId, Pageable pageable);

    /**
     * 根据状态查询举报记录
     */
    Page<Report> findByStatusOrderByCreatedTimeDesc(String status, Pageable pageable);

    /**
     * 检查用户是否已对某物品提交举报
     */
    boolean existsByItemIdAndReporterId(Long itemId, Long reporterId);
    
    /**
     * 根据状态统计举报数量
     */
    long countByStatus(String status);
}
