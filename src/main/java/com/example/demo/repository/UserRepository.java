package com.example.demo.repository;

import com.example.demo.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 用户数据访问接口
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * 根据学号查找用户
     */
    Optional<User> findByStudentId(String studentId);

    /**
     * 检查学号是否存在
     */
    boolean existsByStudentId(String studentId);

    /**
     * 根据手机号查找用户
     */
    Optional<User> findByPhone(String phone);

    /**
     * 根据邮箱查找用户
     */
    Optional<User> findByEmail(String email);

    /**
     * 按关键词搜索用户（姓名、学号、手机号）
     */
    @Query("SELECT u FROM User u WHERE u.name LIKE %:keyword% OR u.studentId LIKE %:keyword% OR u.phone LIKE %:keyword%")
    Page<User> findByKeyword(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 按状态筛选用户
     */
    Page<User> findByStatus(int status, Pageable pageable);
    
    /**
     * 按角色筛选用户
     */
    Page<User> findByRole(User.Role role, Pageable pageable);
    
    /**
     * 统计指定时间之后创建的用户数
     */
    long countByCreatedTimeAfter(LocalDateTime time);
    
    /**
     * 统计指定时间范围内创建的用户数
     */
    long countByCreatedTimeBetween(LocalDateTime start, LocalDateTime end);
}
