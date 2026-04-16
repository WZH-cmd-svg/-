package com.example.demo.controller;

import com.example.demo.dto.PageResult;
import com.example.demo.dto.Result;
import com.example.demo.entity.Item;
import com.example.demo.entity.ItemImage;
import com.example.demo.repository.ItemImageRepository;
import com.example.demo.service.ItemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 物品管理控制器
 * 
 * @author Senior Full Stack Developer
 * @version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/item/api")
@RequiredArgsConstructor
public class ItemController {
    
    private final ItemService itemService;
    private final ItemImageRepository itemImageRepository;
    
    /**
     * 将 Item 对象转换为 Map，包含图片信息
     */
    private Map<String, Object> convertItemToMap(Item item) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", item.getId());
        map.put("title", item.getTitle());
        map.put("description", item.getDescription());
        map.put("type", item.getType());
        map.put("location", item.getLocation());
        map.put("status", item.getStatus());
        map.put("publisherId", item.getPublisherId());
        map.put("viewCount", item.getViewCount());
        map.put("isUrgent", item.getIsUrgent());
        map.put("createdTime", item.getCreatedTime());
        map.put("updatedTime", item.getUpdatedTime());
        // 添加联系人信息
        map.put("contactName", item.getContactName());
        map.put("contactPhone", item.getContactPhone());
        
        // 获取图片信息
        List<ItemImage> images = itemImageRepository.findByItemIdOrderBySortOrder(item.getId());
        List<String> imageUrls = new ArrayList<>();
        for (ItemImage image : images) {
            imageUrls.add(image.getImageUrl());
        }
        map.put("images", imageUrls);
        
        return map;
    }
    
    /**
     * 分页获取物品列表
     * @param page 页码
     * @param size 每页数量
     * @param type 类型（LOST/FOUND）
     * @param categoryId 类别 ID
     * @param status 状态
     * @param keyword 关键词
     * @return 分页结果
     */
    @GetMapping("/list")
    public Result<PageResult<Map<String, Object>>> getItemList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        try {
            // 调用 Service 获取分页数据
            PageResult<Item> pageResult = itemService.getItemsByPage(
                page, size, type, categoryId, status, keyword
            );
            
            // 为每个物品添加图片信息
            List<Map<String, Object>> itemsWithImages = new ArrayList<>();
            for (Item item : pageResult.getList()) {
                Map<String, Object> itemMap = convertItemToMap(item);
                itemsWithImages.add(itemMap);
            }
            
            // 构建返回结果
            PageResult<Map<String, Object>> result = new PageResult<>(
                pageResult.getPageNum(),
                pageResult.getPageSize(),
                pageResult.getTotal(),
                itemsWithImages
            );
            
            log.info("获取物品列表成功，页码：{}, 大小：{}, 总数：{}", 
                    result.getPageNum(), result.getPageSize(), result.getTotal());
            
            return Result.success(result);
            
        } catch (Exception e) {
            log.error("获取物品列表失败", e);
            return Result.error("获取失败：" + e.getMessage());
        }
    }
    
    /**
     * 根据 ID 获取物品详情
     * @param id 物品 ID
     * @return 物品详情
     */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getItemDetail(@PathVariable Long id) {
        try {
            Map<String, Object> detail = itemService.getItemDetail(id);
            
            log.info("获取物品详情成功，ID: {}", id);
            return Result.success(detail);
            
        } catch (Exception e) {
            log.error("获取物品详情失败", e);
            return Result.error("获取失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取相关物品推荐
     * @param id 物品 ID
     * @param limit 推荐数量
     * @return 相关物品列表
     */
    @GetMapping("/{id}/related")
    public Result<List<Map<String, Object>>> getRelatedItems(
            @PathVariable Long id,
            @RequestParam(defaultValue = "6") Integer limit) {
        try {
            List<Map<String, Object>> relatedItems = itemService.getRelatedItems(id, limit);
            
            log.info("获取相关物品推荐成功，ID: {}, 数量：{}", id, relatedItems.size());
            return Result.success(relatedItems);
            
        } catch (Exception e) {
            log.error("获取相关物品推荐失败", e);
            return Result.error("获取失败：" + e.getMessage());
        }
    }
    
    /**
     * 搜索物品
     * @param keyword 关键词
     * @param type 类型
     * @param categoryId 类别 ID
     * @param location 地点
     * @param status 状态（多个用逗号分隔）
     * @param sort 排序方式（time/views/urgent）
     * @param page 页码
     * @param size 每页数量
     * @return 搜索结果
     */
    @GetMapping("/search")
    public Result<PageResult<Map<String, Object>>> searchItems(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String status,
            @RequestParam(required = false, defaultValue = "time") String sort,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            // 解析类别 ID（支持多个）
            List<Long> categoryIds = null;
            if (categoryId != null && !categoryId.trim().isEmpty()) {
                categoryIds = Arrays.stream(categoryId.split(","))
                    .map(Long::parseLong)
                    .toList();
            }
            
            PageResult<Map<String, Object>> result = itemService.searchItems(
                keyword, type, categoryIds, location, status, sort, startDate, endDate, page, size
            );
            
            log.info("搜索物品成功，关键词：{}, 结果数：{}", keyword, result.getTotal());
            return Result.success(result);
            
        } catch (Exception e) {
            log.error("搜索物品失败", e);
            return Result.error("搜索失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取热门搜索词
     * @param limit 数量
     * @return 热门关键词列表
     */
    @GetMapping("/search/hot")
    public Result<List<String>> getHotKeywords(
            @RequestParam(defaultValue = "10") Integer limit) {
        try {
            List<String> hotKeywords = itemService.getHotSearchKeywords(limit);
            return Result.success(hotKeywords);
        } catch (Exception e) {
            log.error("获取热门搜索词失败", e);
            return Result.error("获取失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取搜索建议
     * @param keyword 关键词
     * @param limit 数量
     * @return 建议列表
     */
    @GetMapping("/search/suggest")
    public Result<List<String>> getSearchSuggestions(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "5") Integer limit) {
        try {
            List<String> suggestions = itemService.getSearchSuggestions(keyword, limit);
            return Result.success(suggestions);
        } catch (Exception e) {
            log.error("获取搜索建议失败", e);
            return Result.error("获取失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取统计数据
     * @return 统计数据
     */
    @GetMapping("/statistics")
    public Result<Map<String, Long>> getStatistics() {
        try {
            Map<String, Long> stats = itemService.getStatistics();
            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取统计数据失败", e);
            return Result.error("获取失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取热门物品
     * @param limit 数量
     * @return 热门物品列表
     */
    @GetMapping("/hot")
    public Result<List<Map<String, Object>>> getHotItems(
            @RequestParam(defaultValue = "10") Integer limit) {
        try {
            List<Map<String, Object>> hotItems = itemService.getHotItems(limit);
            return Result.success(hotItems);
        } catch (Exception e) {
            log.error("获取热门物品失败", e);
            return Result.error("获取失败：" + e.getMessage());
        }
    }
    
    /**
     * 删除物品
     * @param id 物品 ID
     * @return 删除结果
     */
    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteItem(@PathVariable Long id) {
        try {
            itemService.deleteItem(id);
            log.info("删除物品成功，ID: {}", id);
            return Result.success();
        } catch (Exception e) {
            log.error("删除物品失败", e);
            return Result.error("删除失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新物品
     * @param id 物品 ID
     * @param updateData 更新数据
     * @return 更新结果
     */
    @PutMapping("/update/{id}")
    public Result<Map<String, Object>> updateItem(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updateData) {
        try {
            // 调用 Service 更新物品
            Item updatedItem = itemService.updateItem(id, updateData);
            
            // 转换为 Map 并返回
            Map<String, Object> result = convertItemToMap(updatedItem);
            
            log.info("更新物品成功，ID: {}", id);
            return Result.success(result);
        } catch (Exception e) {
            log.error("更新物品失败", e);
            return Result.error("更新失败：" + e.getMessage());
        }
    }
}
