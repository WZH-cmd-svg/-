package com.example.demo.repository;

import com.example.demo.entity.SystemLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 系统日志数据访问接口
 */
@Repository
public interface SystemLogRepository extends JpaRepository<SystemLog, Long> {

    /**
     * 分页查询日志（按时间倒序）
     */
    Page<SystemLog> findAllByOrderByCreatedTimeDesc(Pageable pageable);

    /**
     * 根据用户 ID 查询日志
     */
    Page<SystemLog> findByUserIdOrderByCreatedTimeDesc(Long userId, Pageable pageable);

    /**
     * 根据操作类型查询日志
     */
    Page<SystemLog> findByOperationContainingOrderByCreatedTimeDesc(String operation, Pageable pageable);

    /**
     * 查询指定时间之后的日志
     */
    List<SystemLog> findByCreatedTimeAfter(LocalDateTime time);

    /**
     * 删除指定时间之前的日志
     */
    void deleteByCreatedTimeBefore(LocalDateTime time);
}
