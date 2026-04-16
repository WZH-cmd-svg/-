package com.example.demo.repository;

import com.example.demo.entity.Claim;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 认领记录数据访问接口
 */
@Repository
public interface ClaimRepository extends JpaRepository<Claim, Long> {

    /**
     * 根据物品 ID 查询认领记录
     */
    List<Claim> findByItemIdOrderByCreatedTimeDesc(Long itemId);

    /**
     * 根据认领者 ID 查询认领记录
     */
    Page<Claim> findByClaimantIdOrderByCreatedTimeDesc(Long claimantId, Pageable pageable);

    /**
     * 根据认领者 ID 和状态查询认领记录
     */
    Page<Claim> findByClaimantIdAndStatusOrderByCreatedTimeDesc(Long claimantId, String status, Pageable pageable);

    /**
     * 根据发布者 ID 查询认领记录
     */
    Page<Claim> findByPublisherIdOrderByCreatedTimeDesc(Long publisherId, Pageable pageable);
    
    /**
     * 根据发布者 ID 和状态查询认领记录
     */
    Page<Claim> findByPublisherIdAndStatusOrderByCreatedTimeDesc(Long publisherId, String status, Pageable pageable);

    /**
     * 检查用户是否已对某物品提交认领申请（仅检查待审核状态）
     */
    boolean existsByItemIdAndClaimantIdAndStatus(Long itemId, Long claimantId, String status);
    
    /**
     * 检查用户是否已对某物品提交认领申请（任意状态）
     */
    boolean existsByItemIdAndClaimantId(Long itemId, Long claimantId);
    
    /**
     * 查询用户对该物品的认领记录（任意状态）
     */
    List<Claim> findByItemIdAndClaimantIdOrderByCreatedTimeDesc(Long itemId, Long claimantId);

    /**
     * 根据状态查询认领记录
     */
    Page<Claim> findByStatusOrderByCreatedTimeDesc(String status, Pageable pageable);
    
    /**
     * 根据状态统计认领数量
     */
    long countByStatus(String status);
    
    /**
     * 统计指定时间之后创建的认领数
     */
    long countByCreatedTimeAfter(LocalDateTime time);
    
    /**
     * 统计指定时间范围内创建的认领数
     */
    long countByCreatedTimeBetween(LocalDateTime start, LocalDateTime end);
}
