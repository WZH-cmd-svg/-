package com.example.demo.service;

import com.example.demo.entity.Favorite;
import com.example.demo.entity.Item;
import com.example.demo.entity.ItemImage;
import com.example.demo.entity.User;
import com.example.demo.repository.FavoriteRepository;
import com.example.demo.repository.ItemImageRepository;
import com.example.demo.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 收藏服务类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FavoriteService {
    
    private final FavoriteRepository favoriteRepository;
    private final ItemRepository itemRepository;
    private final ItemImageRepository itemImageRepository;
    
    /**
     * 添加收藏
     */
    @Transactional
    public Map<String, Object> addFavorite(Long userId, Long itemId) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 检查是否已收藏
            if (favoriteRepository.existsByUserIdAndItemId(userId, itemId)) {
                result.put("success", false);
                result.put("message", "该物品已在收藏夹中");
                return result;
            }
            
            // 检查物品是否存在
            Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("物品不存在"));
            
            // 创建收藏记录
            Favorite favorite = new Favorite();
            favorite.setUserId(userId);
            favorite.setItemId(itemId);
            
            favoriteRepository.save(favorite);
            
            log.info("✓ 用户 {} 收藏物品 {}", userId, itemId);
            
            result.put("success", true);
            result.put("message", "收藏成功");
            return result;
            
        } catch (Exception e) {
            log.error("添加收藏失败", e);
            result.put("success", false);
            result.put("message", "收藏失败：" + e.getMessage());
            return result;
        }
    }
    
    /**
     * 取消收藏
     */
    @Transactional
    public Map<String, Object> removeFavorite(Long userId, Long itemId) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 查找收藏记录
            Favorite favorite = favoriteRepository.findByUserIdAndItemId(userId, itemId)
                .orElseThrow(() -> new RuntimeException("未找到收藏记录"));
            
            // 删除收藏
            favoriteRepository.delete(favorite);
            
            log.info("✓ 用户 {} 取消收藏物品 {}", userId, itemId);
            
            result.put("success", true);
            result.put("message", "取消收藏成功");
            return result;
            
        } catch (Exception e) {
            log.error("取消收藏失败", e);
            result.put("success", false);
            result.put("message", "取消失败：" + e.getMessage());
            return result;
        }
    }
    
    /**
     * 获取用户的收藏列表
     */
    public Map<String, Object> getFavorites(Long userId, Integer page, Integer size) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Pageable pageable = PageRequest.of(page - 1, size);
            Page<Favorite> favoritePage = favoriteRepository.findByUserId(userId, pageable);
            
            // 获取物品详情和图片（包括已删除的物品）
            List<Map<String, Object>> items = favoritePage.getContent().stream()
                .map(favorite -> {
                    Item item = itemRepository.findById(favorite.getItemId()).orElse(null);
                    if (item == null) {
                        return null;
                    }
                    
                    Map<String, Object> itemMap = new HashMap<>();
                    itemMap.put("id", item.getId());
                    itemMap.put("title", item.getTitle());
                    itemMap.put("description", item.getDescription());
                    itemMap.put("type", item.getType());
                    itemMap.put("location", item.getLocation());
                    itemMap.put("status", item.getStatus());
                    itemMap.put("viewCount", item.getViewCount());
                    itemMap.put("createdTime", item.getCreatedTime());
                    itemMap.put("favoriteTime", favorite.getCreatedTime());
                    
                    // 检查物品是否已删除
                    boolean isDeleted = item.getIsDeleted() != null && item.getIsDeleted() == 1;
                    itemMap.put("isDeleted", isDeleted);
                    
                    // 获取图片信息
                    List<ItemImage> images = itemImageRepository.findByItemIdOrderBySortOrder(item.getId());
                    List<String> imageUrls = new ArrayList<>();
                    for (ItemImage image : images) {
                        imageUrls.add(image.getImageUrl());
                    }
                    itemMap.put("images", imageUrls);
                    
                    return itemMap;
                })
                .filter(item -> item != null)
                .collect(Collectors.toList());
            
            result.put("success", true);
            result.put("data", items);
            result.put("total", favoritePage.getTotalElements());
            result.put("pageNum", page);
            result.put("pageSize", size);
            result.put("totalPages", favoritePage.getTotalPages());
            
            return result;
            
        } catch (Exception e) {
            log.error("获取收藏列表失败", e);
            result.put("success", false);
            result.put("message", "获取失败：" + e.getMessage());
            return result;
        }
    }
    
    /**
     * 检查是否已收藏
     */
    public boolean isFavorite(Long userId, Long itemId) {
        return favoriteRepository.existsByUserIdAndItemId(userId, itemId);
    }
    
    /**
     * 统计收藏数量
     */
    public long countFavorites(Long userId) {
        return favoriteRepository.countByUserId(userId);
    }
}
