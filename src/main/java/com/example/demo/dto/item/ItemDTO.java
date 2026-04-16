package com.example.demo.dto.item;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 物品信息 DTO
 */
@Data
public class ItemDTO {
    
    /**
     * 物品 ID
     */
    private Long id;
    
    /**
     * 物品标题
     */
    private String title;
    
    /**
     * 物品描述
     */
    private String description;
    
    /**
     * 类别 ID
     */
    private Long categoryId;
    
    /**
     * 类别名称
     */
    private String categoryName;
    
    /**
     * 类型：LOST(失物)/FOUND(招领)
     */
    private String type;
    
    /**
     * 地点
     */
    private String location;
    
    /**
     * 丢失/拾取时间
     */
    private LocalDateTime lostTime;
    
    /**
     * 状态：PENDING/CLAIMED/EXPIRED
     */
    private String status;
    
    /**
     * 发布者 ID
     */
    private Long publisherId;
    
    /**
     * 发布者姓名
     */
    private String publisherName;
    
    /**
     * 联系人
     */
    private String contactName;
    
    /**
     * 联系电话
     */
    private String contactPhone;
    
    /**
     * 联系 QQ
     */
    private String contactQq;
    
    /**
     * 浏览次数
     */
    private Integer viewCount;
    
    /**
     * 是否紧急
     */
    private Integer isUrgent;
    
    /**
     * 图片列表
     */
    private List<String> images;
    
    /**
     * 标签列表
     */
    private List<String> tags;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedTime;
}
