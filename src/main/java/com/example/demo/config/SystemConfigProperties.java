package com.example.demo.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 系统配置属性
 */
@Data
@Component
@ConfigurationProperties(prefix = "system.config")
public class SystemConfigProperties {
    
    /**
     * 网站名称
     */
    private String siteName = "校园失物招领系统";
    
    /**
     * 网站标题
     */
    private String siteTitle = "校园失物招领 - 让爱传递";
    
    /**
     * 网站描述
     */
    private String siteDescription = "为全校师生提供便捷的失物招领服务";
    
    /**
     * 每页显示数量
     */
    private Integer pageSize = 10;
    
    /**
     * 图片最大大小 (MB)
     */
    private Integer maxFileSize = 5;
    
    /**
     * 允许的图片类型
     */
    private String allowedImageTypes = "jpg,jpeg,png,gif";
    
    /**
     * 物品保留天数
     */
    private Integer itemRetentionDays = 30;
    
    /**
     * 认领超时天数
     */
    private Integer claimTimeoutDays = 7;
}
