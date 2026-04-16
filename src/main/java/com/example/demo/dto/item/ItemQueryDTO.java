package com.example.demo.dto.item;

import lombok.Data;

/**
 * 物品查询参数 DTO
 */
@Data
public class ItemQueryDTO {
    
    /**
     * 类型：LOST/FOUND
     */
    private String type;
    
    /**
     * 类别 ID
     */
    private Long categoryId;
    
    /**
     * 状态
     */
    private String status;
    
    /**
     * 关键词
     */
    private String keyword;
    
    /**
     * 页码
     */
    private Integer pageNum = 1;
    
    /**
     * 每页数量
     */
    private Integer pageSize = 10;
    
    /**
     * 排序字段
     */
    private String sortBy = "created_time";
    
    /**
     * 排序方式：asc/desc
     */
    private String sortOrder = "desc";
}
