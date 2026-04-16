package com.example.demo.dto.item;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 物品发布请求 DTO
 */
@Data
public class PublishItemDTO {
    
    /**
     * 物品标题
     */
    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题长度不能超过 200 个字符")
    private String title;
    
    /**
     * 物品描述
     */
    @NotBlank(message = "描述不能为空")
    private String description;
    
    /**
     * 类别 ID
     */
    @NotNull(message = "请选择物品类别")
    private Long categoryId;
    
    /**
     * 类型：LOST(失物)/FOUND(招领)
     */
    @NotBlank(message = "请选择物品类型")
    private String type;
    
    /**
     * 地点
     */
    @NotBlank(message = "请填写地点")
    @Size(max = 200, message = "地点长度不能超过 200 个字符")
    private String location;
    
    /**
     * 丢失/拾取时间
     */
    @NotNull(message = "请选择丢失/拾取时间")
    private LocalDateTime lostTime;
    
    /**
     * 联系人
     */
    @Size(max = 100, message = "联系人长度不能超过 100 个字符")
    private String contactName;
    
    /**
     * 联系电话
     */
    @Size(max = 20, message = "联系电话格式不正确")
    private String contactPhone;
    
    /**
     * 联系 QQ
     */
    @Size(max = 20, message = "QQ 号格式不正确")
    private String contactQq;
    
    /**
     * 是否紧急
     */
    private Integer isUrgent = 0;
    
    /**
     * 图片 URLs（逗号分隔）
     */
    private String images;
    
    /**
     * 标签列表
     */
    private List<String> tags;
}
