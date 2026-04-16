package com.example.demo.service;

import com.example.demo.dto.PageResult;
import com.example.demo.entity.Item;
import com.example.demo.entity.ItemImage;
import com.example.demo.entity.ItemTag;
import com.example.demo.entity.Tag;

import java.util.List;
import java.util.Map;

/**
 * 物品服务接口
 */
public interface ItemService {
    
    /**
     * 发布物品
     * @param item 物品信息
     * @param imageUrls 图片 URL 列表
     * @param tagNames 标签名称列表
     * @return 发布后的物品
     */
    Item publishItem(Item item, List<String> imageUrls, List<String> tagNames);
    
    /**
     * 根据 ID 获取物品详情
     * @param id 物品 ID
     * @return 物品信息
     */
    Item getItemById(Long id);
    
    /**
     * 分页查询物品列表
     * @param page 页码
     * @param size 每页数量
     * @param type 类型（LOST/FOUND）
     * @param categoryId 类别 ID
     * @param status 状态
     * @param keyword 关键词
     * @return 分页结果
     */
    PageResult<Item> getItemsByPage(int page, int size, String type, Long categoryId, 
                                    String status, String keyword);
    
    /**
     * 获取物品详情（包含图片、标签、发布者信息）
     * @param id 物品 ID
     * @return 物品详情 Map
     */
    Map<String, Object> getItemDetail(Long id);
    
    /**
     * 获取相关物品推荐
     * @param itemId 物品 ID
     * @param limit 推荐数量
     * @return 相关物品列表
     */
    List<Map<String, Object>> getRelatedItems(Long itemId, int limit);
    
    /**
     * 搜索物品（支持关键词、高级搜索）
     * @param keyword 关键词
     * @param type 类型（可选）
     * @param categoryIds 类别 ID 列表（可选）
     * @param location 地点（可选）
     * @param status 状态（可选，多个用逗号分隔）
     * @param sort 排序方式（time/views/urgent）
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @param page 页码
     * @param size 每页数量
     * @return 分页结果
     */
    PageResult<Map<String, Object>> searchItems(String keyword, String type, List<Long> categoryIds, 
                                                 String location, String status, String sort,
                                                 String startDate, String endDate,
                                                 int page, int size);
    
    /**
     * 获取热门搜索词
     * @param limit 数量
     * @return 热门关键词列表
     */
    List<String> getHotSearchKeywords(int limit);
    
    /**
     * 搜索建议（自动补全）
     * @param keyword 输入关键词
     * @param limit 建议数量
     * @return 建议关键词列表
     */
    List<String> getSearchSuggestions(String keyword, int limit);
    
    /**
     * 增加浏览次数
     * @param itemId 物品 ID
     */
    void incrementViewCount(Long itemId);
    
    /**
     * 获取统计数据
     * @return 统计数据 Map
     */
    Map<String, Long> getStatistics();
    
    /**
     * 获取热门物品列表
     * @param limit 数量
     * @return 热门物品列表
     */
    List<Map<String, Object>> getHotItems(int limit);
    
    /**
     * 删除物品
     * @param id 物品 ID
     */
    void deleteItem(Long id);
    
    /**
     * 更新物品
     * @param id 物品 ID
     * @param updateData 更新数据
     * @return 更新后的物品
     */
    Item updateItem(Long id, Map<String, Object> updateData);
}
