package com.example.demo.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 用户实体类
 */
@Entity
@Table(name = "users",
    indexes = {
        @Index(name = "idx_student_id", columnList = "student_id"),
        @Index(name = "idx_phone", columnList = "phone"),
        @Index(name = "idx_email", columnList = "email"),
        @Index(name = "idx_role", columnList = "role")
    })
@Data
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 学号/工号
     */
    @Column(name = "student_id", unique = true, nullable = false, length = 50)
    private String studentId;

    /**
     * 姓名
     */
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /**
     * 密码 (加密)
     */
    @Column(name = "password", nullable = false, length = 255)
    private String password;

    /**
     * 手机号
     */
    @Column(name = "phone", length = 20)
    private String phone;

    /**
     * 邮箱
     */
    @Column(name = "email", length = 100)
    private String email;

    /**
     * 学院/部门
     */
    @Column(name = "department", length = 100)
    private String department;
    
    /**
     * 昵称
     */
    @Column(name = "nickname", length = 50)
    private String nickname;

    /**
     * 角色：USER/ADMIN
     */
    @Column(name = "role", length = 20)
    @Enumerated(EnumType.STRING)
    private Role role = Role.USER;

    /**
     * 状态：0 禁用/1 正常
     */
    @Column(name = "status")
    private Integer status = 1;

    /**
     * 头像 URL
     */
    @Column(name = "avatar", length = 255)
    private String avatar;

    /**
     * 信用积分
     */
    @Column(name = "credit_score")
    private Integer creditScore = 100;

    /**
     * 创建时间
     */
    @Column(name = "created_time", updatable = false)
    @CreationTimestamp
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @Column(name = "updated_time")
    @UpdateTimestamp
    private LocalDateTime updatedTime;

    /**
     * 角色枚举
     */
    public enum Role {
        USER, ADMIN
    }
}
