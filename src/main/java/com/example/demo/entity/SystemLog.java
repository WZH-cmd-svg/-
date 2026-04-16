package com.example.demo.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 系统日志实体类
 */
@Entity
@Table(name = "system_logs")
@Data
public class SystemLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 用户 ID
     */
    @Column(name = "user_id")
    private Long userId;

    /**
     * 用户名
     */
    @Column(name = "username", length = 100)
    private String username;

    /**
     * 操作
     */
    @Column(name = "operation", length = 100)
    private String operation;

    /**
     * IP 地址
     */
    @Column(name = "ip_address", length = 50)
    private String ipAddress;

    /**
     * 请求 URL
     */
    @Column(name = "request_url", length = 255)
    private String requestUrl;

    /**
     * 请求参数
     */
    @Column(name = "parameters", columnDefinition = "TEXT")
    private String parameters;

    /**
     * 浏览器信息
     */
    @Column(name = "user_agent", length = 500)
    private String userAgent;

    /**
     * 执行时间 (ms)
     */
    @Column(name = "execution_time")
    private Integer executionTime;

    /**
     * 状态：0 失败/1 成功
     */
    @Column(name = "status")
    private Integer status = 1;

    /**
     * 错误信息
     */
    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    /**
     * 创建时间
     */
    @Column(name = "created_time", updatable = false)
    @CreationTimestamp
    private LocalDateTime createdTime;
}
