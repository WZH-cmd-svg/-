package com.example.demo.service.impl;

import com.example.demo.dto.PageResult;
import com.example.demo.entity.Category;
import com.example.demo.entity.Item;
import com.example.demo.entity.ItemImage;
import com.example.demo.entity.ItemTag;
import com.example.demo.entity.Tag;
import com.example.demo.entity.User;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.ItemImageRepository;
import com.example.demo.repository.ItemRepository;
import com.example.demo.repository.ItemTagRepository;
import com.example.demo.repository.TagRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.ItemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.framework.AopContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 物品服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {
    
    private final ItemRepository itemRepository;
    private final ItemImageRepository itemImageRepository;
    private final TagRepository tagRepository;
    private final ItemTagRepository itemTagRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    
    @PersistenceContext
    private EntityManager entityManager;
    
    /**
     * 发布物品（带图片和标签）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Item publishItem(Item item, List<String> imageUrls, List<String> tagNames) {
        try {
            // 1. 保存物品基本信息
            item.setStatus("PENDING");
            item.setViewCount(0);
            item.setCreatedTime(LocalDateTime.now());
            item.setUpdatedTime(LocalDateTime.now());
            
            Item savedItem = itemRepository.save(item);
            log.info("✓ 物品基本信息保存成功，ID: {}", savedItem.getId());
            
            // 2. 保存图片信息
            if (imageUrls != null && !imageUrls.isEmpty()) {
                List<ItemImage> images = new ArrayList<>();
                for (int i = 0; i < imageUrls.size(); i++) {
                    String[] urls = imageUrls.get(i).split("\\|");
                    String imageUrl = urls[0];
                    String thumbnailUrl = urls.length > 1 ? urls[1] : imageUrl;
                    
                    ItemImage image = new ItemImage();
                    image.setItemId(savedItem.getId());
                    image.setImageUrl(imageUrl);
                    image.setThumbnailUrl(thumbnailUrl);
                    image.setSortOrder(i);
                    images.add(image);
                }
                itemImageRepository.saveAll(images);
                log.info("✓ 保存 {} 张图片成功", images.size());
            }
            
            // 3. 保存标签
            if (tagNames != null && !tagNames.isEmpty()) {
                List<ItemTag> itemTags = new ArrayList<>();
                for (String tagName : tagNames) {
                    if (tagName == null || tagName.trim().isEmpty()) {
                        continue;
                    }
                    
                    String trimmedName = tagName.trim();
                    
                    // 查找或创建标签
                    Tag tag = tagRepository.findByNameOrNull(trimmedName);
                    if (tag == null) {
                        tag = new Tag();
                        tag.setName(trimmedName);
                        tag.setUsageCount(0);
                        tag.setIsHot(0);
                        tag = tagRepository.save(tag);
                        log.info("✓ 创建新标签：{}", trimmedName);
                    }
                    
                    // 增加标签使用次数
                    tag.setUsageCount(tag.getUsageCount() + 1);
                    tagRepository.save(tag);
                    
                    // 创建物品 - 标签关联
                    ItemTag itemTag = new ItemTag();
                    itemTag.setItemId(savedItem.getId());
                    itemTag.setTagId(tag.getId());
                    itemTag.setCreatedTime(LocalDateTime.now());
                    itemTags.add(itemTag);
                }
                
                if (!itemTags.isEmpty()) {
                    itemTagRepository.saveAll(itemTags);
                    log.info("✓ 保存 {} 个标签关联成功", itemTags.size());
                }
            }
            
            log.info("✓ 物品发布成功，ID: {}, 标题：{}", savedItem.getId(), savedItem.getTitle());
            return savedItem;
            
        } catch (Exception e) {
            log.error("发布物品失败", e);
            throw new RuntimeException("发布失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public Item getItemById(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("物品不存在"));
    }
    
    /**
     * 分页查询物品列表 (优化版：使用数据库查询)
     * @param page 页码（从 1 开始）
     * @param size 每页数量
     * @param type 类型（lost/found）
     * @param categoryId 类别 ID
     * @param status 状态
     * @param keyword 关键词
     * @return 分页结果
     */
    @Override
    public PageResult<Item> getItemsByPage(int page, int size, String type, Long categoryId, 
                                           String status, String keyword) {
        try {
            // 构建分页和排序信息
            Sort sort = Sort.by(Sort.Direction.DESC, "createdTime");
            Pageable pageable = PageRequest.of(page - 1, size, sort);
            
            Page<Item> itemPage;
            
            // 根据条件查询 - 优先使用数据库查询
            if (type != null && categoryId == null && status == null && 
                (keyword == null || keyword.trim().isEmpty())) {
                // 仅按类型查询
                itemPage = itemRepository.findByType(type, pageable);
            } else if (categoryId != null && type == null && status == null && 
                       (keyword == null || keyword.trim().isEmpty())) {
                // 仅按类别查询
                itemPage = itemRepository.findByCategoryIdOrderByCreatedTimeDesc(categoryId, pageable);
            } else if (status != null && type == null && categoryId == null && 
                       (keyword == null || keyword.trim().isEmpty())) {
                // 仅按状态查询
                itemPage = itemRepository.findByStatus(status, pageable);
            } else if ((keyword != null && !keyword.trim().isEmpty()) && 
                       type == null && categoryId == null && status == null) {
                // 仅按关键词查询
                itemPage = itemRepository.findByKeyword(keyword.trim(), pageable);
            } else if (type == null && categoryId == null && status == null && 
                       (keyword == null || keyword.trim().isEmpty())) {
                // 无条件查询
                itemPage = itemRepository.findAllByOrderByCreatedTimeDesc(pageable);
            } else {
                // 多条件组合查询 - 使用内存过滤（简化实现）
                // TODO: 后续可使用 JPA Specification 优化为数据库查询
                List<Item> allItems = itemRepository.findAll();
                List<Item> filteredItems = new ArrayList<>();
                
                for (Item item : allItems) {
                    // 排除已删除的物品
                    if (item.getIsDeleted() != null && item.getIsDeleted() == 1) {
                        continue;
                    }
                    // 只允许显示待审核(PENDING)或已发布(PUBLISHED)的物品
                    if (!"PENDING".equals(item.getStatus()) && !"PUBLISHED".equals(item.getStatus())) {
                        continue;
                    }
                    // 类型筛选
                    if (type != null && !type.equals(item.getType())) {
                        continue;
                    }
                    // 类别筛选
                    if (categoryId != null && !categoryId.equals(item.getCategoryId())) {
                        continue;
                    }
                    // 状态筛选
                    if (status != null && !status.equals(item.getStatus())) {
                        continue;
                    }
                    // 关键词筛选（标题、描述）
                    if (keyword != null && !keyword.trim().isEmpty()) {
                        String kw = keyword.trim().toLowerCase();
                        boolean matchTitle = item.getTitle().toLowerCase().contains(kw);
                        boolean matchDesc = item.getDescription() != null && 
                                          item.getDescription().toLowerCase().contains(kw);
                        if (!matchTitle && !matchDesc) {
                            continue;
                        }
                    }
                    
                    filteredItems.add(item);
                }
                
                // 手动分页
                int total = filteredItems.size();
                int fromIndex = (page - 1) * size;
                int toIndex = Math.min(fromIndex + size, total);
                
                List<Item> pagedList = fromIndex < total ? 
                    filteredItems.subList(fromIndex, toIndex) : new ArrayList<>();
                
                itemPage = new org.springframework.data.domain.PageImpl<>(
                    pagedList, pageable, total);
            }
            
            // 构建分页结果
            PageResult<Item> result = new PageResult<>(
                itemPage.getNumber() + 1,
                itemPage.getSize(),
                itemPage.getTotalElements(),
                itemPage.getContent()
            );
            
            log.info("分页查询物品列表，页码：{}, 大小：{}, 总数：{}", 
                    result.getPageNum(), result.getPageSize(), result.getTotal());
            
            return result;
            
        } catch (Exception e) {
            log.error("分页查询物品列表失败", e);
            throw new RuntimeException("查询失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 获取物品详情 (包含图片、标签、类别、发布者信息)
     * @param id 物品 ID
     * @return 物品详情 Map
     */
    @Override
    public Map<String, Object> getItemDetail(Long id) {
        try {
            // 1. 获取物品基本信息
            Item item = itemRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("物品不存在"));
                    
            // 2. 构建详情 Map
            Map<String, Object> detailMap = buildItemDetailMapBase(item);
                
            // 3. 异步增加浏览次数 (通过代理调用，确保事务生效)
            try {
                ((ItemServiceImpl) AopContext.currentProxy()).incrementViewCountAsync(id);
            } catch (Exception e) {
                log.warn("增加浏览次数失败，物品 ID: {}", id, e);
            }
                    
            log.info("获取物品详情成功，ID: {}, 标题：{}", id, item.getTitle());
            return detailMap;
                    
        } catch (Exception e) {
            log.error("获取物品详情失败", e);
            throw new RuntimeException("获取详情失败：" + e.getMessage(), e);
        }
    }
        
    /**
     * 构建物品详情 Map 基础信息 (不更新浏览次数)
     */
    private Map<String, Object> buildItemDetailMapBase(Item item) throws Exception {
        Map<String, Object> detailMap = new HashMap<>();
        detailMap.put("id", item.getId());
        detailMap.put("title", item.getTitle());
        detailMap.put("description", item.getDescription());
        detailMap.put("type", item.getType());
        detailMap.put("location", item.getLocation());
        detailMap.put("status", item.getStatus());
        detailMap.put("viewCount", item.getViewCount());
        detailMap.put("isUrgent", item.getIsUrgent());
        detailMap.put("createdTime", item.getCreatedTime());
        detailMap.put("updatedTime", item.getUpdatedTime());
        // 添加联系人信息
        detailMap.put("contactName", item.getContactName());
        detailMap.put("contactPhone", item.getContactPhone());
            
        // 获取图片列表
        List<ItemImage> images = itemImageRepository.findByItemIdOrderBySortOrder(item.getId());
        List<String> imageUrls = new ArrayList<>();
        for (ItemImage image : images) {
            imageUrls.add(image.getImageUrl());
        }
        detailMap.put("images", imageUrls);
            
        // 获取标签列表
        List<ItemTag> itemTags = itemTagRepository.findByItemId(item.getId());
        List<Map<String, Object>> tags = new ArrayList<>();
        for (ItemTag itemTag : itemTags) {
            Tag tag = tagRepository.findById(itemTag.getTagId()).orElse(null);
            if (tag != null) {
                Map<String, Object> tagMap = new HashMap<>();
                tagMap.put("id", tag.getId());
                tagMap.put("name", tag.getName());
                tagMap.put("usageCount", tag.getUsageCount());
                tags.add(tagMap);
            }
        }
        detailMap.put("tags", tags);
            
        // 获取类别信息
        Category category = categoryRepository.findById(item.getCategoryId()).orElse(null);
        if (category != null) {
            Map<String, Object> categoryMap = new HashMap<>();
            categoryMap.put("id", category.getId());
            categoryMap.put("name", category.getName());
            detailMap.put("category", categoryMap);
        }
            
        // 获取发布者信息
        User publisher = userRepository.findById(item.getPublisherId()).orElse(null);
        if (publisher != null) {
            Map<String, Object> publisherMap = new HashMap<>();
            publisherMap.put("id", publisher.getId());
            publisherMap.put("username", publisher.getName());
            publisherMap.put("avatar", publisher.getAvatar());
            // 隐藏手机号中间四位
            String phone = publisher.getPhone();
            if (phone != null && phone.length() == 11) {
                String maskedPhone = phone.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
                publisherMap.put("phone", maskedPhone);
            } else {
                publisherMap.put("phone", "未提供");
            }
            publisherMap.put("creditScore", publisher.getCreditScore());
            detailMap.put("publisher", publisherMap);
        }
            
        return detailMap;
    }
    
    /**
     * 异步增加浏览次数 (在事务外执行)
     */
    @Transactional(rollbackFor = Exception.class)
    private void incrementViewCountAsync(Long itemId) {
        // 使用新的事务执行更新操作
        try {
            incrementViewCount(itemId);
        } catch (Exception e) {
            log.error("增加浏览次数失败，物品 ID: {}", itemId, e);
        }
    }
    
    /**
     * 获取相关物品推荐（基于类别和标签的加权评分）
     * @param itemId 物品 ID
     * @param limit 推荐数量
     * @return 相关物品列表
     */
    @Override
    public List<Map<String, Object>> getRelatedItems(Long itemId, int limit) {
        try {
            // 1. 获取当前物品的标签和类别
            Item currentItem = itemRepository.findById(itemId)
                    .orElseThrow(() -> new RuntimeException("物品不存在"));
            
            List<ItemTag> currentItemTags = itemTagRepository.findByItemId(itemId);
            List<Long> currentTagIds = new ArrayList<>();
            for (ItemTag itemTag : currentItemTags) {
                currentTagIds.add(itemTag.getTagId());
            }
            
            // 2. 过滤出未删除且状态为待审核或已发布的物品
            List<Item> allItems = itemRepository.findAll();
            allItems = allItems.stream()
                .filter(item -> (item.getIsDeleted() == null || item.getIsDeleted() == 0)
                             && ("PENDING".equals(item.getStatus()) || "PUBLISHED".equals(item.getStatus())))
                .collect(java.util.stream.Collectors.toList());
            
            List<Map<String, Object>> relatedItems = new ArrayList<>();
            
            for (Item item : allItems) {
                if (item.getId().equals(itemId)) {
                    continue; // 跳过自己
                }
                
                int score = 0;
                
                // 同类别加分
                if (item.getCategoryId().equals(currentItem.getCategoryId())) {
                    score += 10;
                }
                
                // 相同标签加分
                List<ItemTag> otherItemTags = itemTagRepository.findByItemId(item.getId());
                for (ItemTag otherTag : otherItemTags) {
                    if (currentTagIds.contains(otherTag.getTagId())) {
                        score += 5;
                    }
                }
                
                // 分数大于 0 才加入推荐列表
                if (score > 0) {
                    Map<String, Object> itemMap = new HashMap<>();
                    itemMap.put("id", item.getId());
                    itemMap.put("title", item.getTitle());
                    itemMap.put("type", item.getType());
                    itemMap.put("viewCount", item.getViewCount());
                    itemMap.put("createdTime", item.getCreatedTime());
                    itemMap.put("score", score); // 相关度分数
                    
                    // 获取第一张图片
                    List<ItemImage> images = itemImageRepository.findByItemIdOrderBySortOrder(item.getId());
                    if (!images.isEmpty()) {
                        itemMap.put("image", images.get(0).getImageUrl());
                    }
                    
                    relatedItems.add(itemMap);
                }
            }
            
            // 按相关度排序并取前 N 个
            relatedItems.sort((a, b) -> {
                Integer scoreA = (Integer) a.get("score");
                Integer scoreB = (Integer) b.get("score");
                return scoreB.compareTo(scoreA); // 降序
            });
            
            if (relatedItems.size() > limit) {
                relatedItems = relatedItems.subList(0, limit);
            }
            
            log.info("获取相关物品推荐成功，物品 ID: {}, 推荐数量：{}", itemId, relatedItems.size());
            return relatedItems;
            
        } catch (Exception e) {
            log.error("获取相关物品推荐失败", e);
            throw new RuntimeException("获取推荐失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public PageResult<Map<String, Object>> searchItems(String keyword, String type, List<Long> categoryIds,
                                                        String location, String status, String sort,
                                                        String startDate, String endDate,
                                                        int page, int size) {
        try {
            // 1. 获取所有物品（仅包含待审核或已发布的）
            List<Item> allItems = itemRepository.findAll().stream()
                .filter(item -> (item.getIsDeleted() == null || item.getIsDeleted() == 0)
                             && ("PENDING".equals(item.getStatus()) || "PUBLISHED".equals(item.getStatus())))
                .collect(java.util.stream.Collectors.toList());
            List<Item> filteredItems = new ArrayList<>();
            
            // 解析状态参数（多个状态用逗号分隔）
            List<String> statusList = null;
            if (status != null && !status.trim().isEmpty()) {
                statusList = Arrays.asList(status.split(","));
            }
            
            // 解析日期范围
            LocalDateTime startDateTime = null;
            LocalDateTime endDateTime = null;
            if (startDate != null && !startDate.trim().isEmpty()) {
                startDateTime = LocalDate.parse(startDate).atStartOfDay();
            }
            if (endDate != null && !endDate.trim().isEmpty()) {
                endDateTime = LocalDate.parse(endDate).atStartOfDay();
            }
            
            // 2. 多条件过滤
            for (Item item : allItems) {
                boolean match = true;
                
                // 关键词匹配（标题、描述）
                if (keyword != null && !keyword.trim().isEmpty()) {
                    String kw = keyword.trim().toLowerCase();
                    boolean matchTitle = item.getTitle().toLowerCase().contains(kw);
                    boolean matchDesc = item.getDescription() != null && 
                                      item.getDescription().toLowerCase().contains(kw);
                    
                    if (!matchTitle && !matchDesc) {
                        match = false;
                    }
                }
                
                // 类型筛选
                if (type != null && !type.isEmpty() && !type.equals(item.getType())) {
                    match = false;
                }
                
                // 类别筛选（支持多个）
                if (categoryIds != null && !categoryIds.isEmpty() && 
                    (item.getCategoryId() == null || !categoryIds.contains(item.getCategoryId()))) {
                    match = false;
                }
                
                // 状态筛选
                if (statusList != null && !statusList.contains(item.getStatus())) {
                    match = false;
                }
                
                // 地点筛选
                if (location != null && !location.trim().isEmpty() && 
                    item.getLocation() != null) {
                    if (!item.getLocation().toLowerCase().contains(location.trim().toLowerCase())) {
                        match = false;
                    }
                }
                
                // 时间范围筛选
                if (startDateTime != null && item.getCreatedTime() != null) {
                    if (item.getCreatedTime().isBefore(startDateTime)) {
                        match = false;
                    }
                }
                if (endDateTime != null && item.getCreatedTime() != null) {
                    // 结束日期应该包含当天，所以设置为第二天的开始时间
                    if (item.getCreatedTime().isAfter(endDateTime.plusDays(1))) {
                        match = false;
                    }
                }
                
                if (match) {
                    filteredItems.add(item);
                }
            }
            
            // 3. 根据指定方式排序
            if ("views".equals(sort)) {
                // 按浏览量排序
                filteredItems.sort((a, b) -> b.getViewCount().compareTo(a.getViewCount()));
            } else if ("urgent".equals(sort)) {
                // 按紧急程度排序
                filteredItems.sort((a, b) -> {
                    if (a.getIsUrgent() != b.getIsUrgent()) {
                        return b.getIsUrgent() - a.getIsUrgent();
                    }
                    return b.getCreatedTime().compareTo(a.getCreatedTime());
                });
            } else {
                // 默认按时间排序（time）
                filteredItems.sort((a, b) -> b.getCreatedTime().compareTo(a.getCreatedTime()));
            }
            
            // 4. 分页
            int total = filteredItems.size();
            
            // 边界条件处理
            if (size <= 0) {
                size = 10; // 默认大小
            }
            if (page < 1) {
                page = 1; // 最小页码
            }
            
            int fromIndex = (page - 1) * size;
            int toIndex = Math.min(fromIndex + size, total);
            
            List<Item> pagedList = fromIndex < total ? 
                filteredItems.subList(fromIndex, toIndex) : new ArrayList<>();
            
            // 5. 转换为 Map
            List<Map<String, Object>> result = new ArrayList<>();
            for (Item item : pagedList) {
                Map<String, Object> itemMap = new HashMap<>();
                itemMap.put("id", item.getId());
                itemMap.put("title", item.getTitle());
                itemMap.put("description", item.getDescription());
                itemMap.put("type", item.getType());
                itemMap.put("location", item.getLocation());
                itemMap.put("status", item.getStatus());
                itemMap.put("viewCount", item.getViewCount());
                itemMap.put("isUrgent", item.getIsUrgent());
                itemMap.put("createdTime", item.getCreatedTime());
                itemMap.put("contactName", item.getContactName());
                itemMap.put("contactPhone", item.getContactPhone());
                
                // 获取第一张图片
                List<ItemImage> images = itemImageRepository.findByItemIdOrderBySortOrder(item.getId());
                List<String> imageList = new ArrayList<>();
                if (!images.isEmpty()) {
                    for (ItemImage image : images) {
                        imageList.add(image.getImageUrl());
                    }
                    itemMap.put("images", imageList);
                }
                
                result.add(itemMap);
            }
            
            PageResult<Map<String, Object>> pageResult = new PageResult<>(page, size, (long) total, result);
            
            log.info("搜索物品，关键词：{}, 类型：{}, 类别：{}, 地点：{}, 排序：{}, 开始日期：{}, 结束日期：{}, 结果数：{}", 
                    keyword, type, categoryIds, location, sort, startDate, endDate, total);
            
            return pageResult;
            
        } catch (Exception e) {
            log.error("搜索物品失败", e);
            throw new RuntimeException("搜索失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 批量获取物品图片 (解决 N+1 问题)
     * @param items 物品列表
     * @return 物品 ID -> 图片列表的映射
     */
    private Map<Long, List<ItemImage>> batchGetItemImages(List<Item> items) {
        Map<Long, List<ItemImage>> resultMap = new HashMap<>();
        
        if (items == null || items.isEmpty()) {
            return resultMap;
        }
        
        List<Long> itemIds = items.stream()
            .map(Item::getId)
            .toList();
        
        // 一次性查询所有物品的图片
        List<ItemImage> allImages = itemImageRepository.findByItemIdIn(itemIds);
        
        // 按物品 ID 分组
        for (ItemImage image : allImages) {
            resultMap.computeIfAbsent(image.getItemId(), k -> new ArrayList<>()).add(image);
        }
        
        // 对每个物品的图片排序
        resultMap.values().forEach(imgList -> 
            imgList.sort((a, b) -> Integer.compare(a.getSortOrder(), b.getSortOrder()))
        );
        
        return resultMap;
    }
    
    @Override
    public List<String> getHotSearchKeywords(int limit) {
        // 简化实现：返回热门标签
        try {
            List<Tag> hotTags = tagRepository.findAllOrderByUsageCountDesc(
                org.springframework.data.domain.PageRequest.of(0, limit)
            );
            
            List<String> keywords = new ArrayList<>();
            for (Tag tag : hotTags) {
                keywords.add(tag.getName());
            }
            
            return keywords;
            
        } catch (Exception e) {
            log.error("获取热门搜索词失败", e);
            return new ArrayList<>();
        }
    }
    
    @Override
    public List<String> getSearchSuggestions(String keyword, int limit) {
        try {
            if (keyword == null || keyword.trim().isEmpty()) {
                return new ArrayList<>();
            }
            
            List<String> suggestions = new ArrayList<>();
            String kw = keyword.trim().toLowerCase();
            
            // 从标签中获取建议
            List<Tag> allTags = tagRepository.findAll();
            for (Tag tag : allTags) {
                if (tag.getName().toLowerCase().contains(kw)) {
                    suggestions.add(tag.getName());
                    if (suggestions.size() >= limit) {
                        break;
                    }
                }
            }
            
            return suggestions;
            
        } catch (Exception e) {
            log.error("获取搜索建议失败", e);
            return new ArrayList<>();
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW)
    public void incrementViewCount(Long itemId) {
        itemRepository.incrementViewCount(itemId);
    }
    
    @Override
    public Map<String, Long> getStatistics() {
        try {
            Map<String, Long> stats = new HashMap<>();
            
            // 统计失物数量
            long lostCount = itemRepository.countByType("LOST");
            stats.put("lost", lostCount);
            
            // 统计招领数量
            long foundCount = itemRepository.countByType("FOUND");
            stats.put("found", foundCount);
            
            // 统计已认领数量
            long claimedCount = itemRepository.countByStatus("CLAIMED");
            stats.put("claimed", claimedCount);
            
            return stats;
        } catch (Exception e) {
            log.error("获取统计数据失败", e);
            Map<String, Long> emptyStats = new HashMap<>();
            emptyStats.put("lost", 0L);
            emptyStats.put("found", 0L);
            emptyStats.put("claimed", 0L);
            return emptyStats;
        }
    }
    
    @Override
    public List<Map<String, Object>> getHotItems(int limit) {
        try {
            // 获取浏览次数最多的前 N 个物品（包括浏览量为 0 的）
            List<Item> allItems = itemRepository.findAllByOrderByViewCountDesc(
                org.springframework.data.domain.PageRequest.of(0, 100) // 先获取 100 个
            ).getContent();
            
            // 过滤出状态为 PENDING 的物品
            List<Item> hotItems = allItems.stream()
                .filter(item -> "PENDING".equals(item.getStatus()))
                .limit(limit)
                .collect(java.util.stream.Collectors.toList());
            
            List<Map<String, Object>> result = new ArrayList<>();
            for (Item item : hotItems) {
                Map<String, Object> itemMap = new HashMap<>();
                itemMap.put("id", item.getId());
                itemMap.put("title", item.getTitle());
                itemMap.put("type", item.getType());
                itemMap.put("location", item.getLocation());
                itemMap.put("viewCount", item.getViewCount());
                itemMap.put("isUrgent", item.getIsUrgent());
                itemMap.put("createdTime", item.getCreatedTime());
                
                // 获取第一张图片
                List<ItemImage> images = itemImageRepository.findByItemIdOrderBySortOrder(item.getId());
                if (!images.isEmpty()) {
                    itemMap.put("image", images.get(0).getImageUrl());
                }
                
                result.add(itemMap);
            }
            
            return result;
        } catch (Exception e) {
            log.error("获取热门物品失败", e);
            return new ArrayList<>();
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteItem(Long id) {
        try {
            // 检查物品是否存在
            Item item = itemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("物品不存在"));
            
            // 软删除：标记为已删除状态
            item.setIsDeleted(1);
            item.setStatus("DELETED");
            item.setUpdatedTime(LocalDateTime.now());
            itemRepository.save(item);
            
            log.info("✓ 软删除物品成功，ID: {}", id);
            
        } catch (Exception e) {
            log.error("删除物品失败", e);
            throw new RuntimeException("删除失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Item updateItem(Long id, Map<String, Object> updateData) {
        try {
            // 检查物品是否存在
            Item item = itemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("物品不存在"));
            
            // 更新基本信息
            if (updateData.containsKey("title")) {
                item.setTitle((String) updateData.get("title"));
            }
            if (updateData.containsKey("description")) {
                item.setDescription((String) updateData.get("description"));
            }
            if (updateData.containsKey("type")) {
                item.setType((String) updateData.get("type"));
            }
            if (updateData.containsKey("location")) {
                item.setLocation((String) updateData.get("location"));
            }
            if (updateData.containsKey("status")) {
                item.setStatus((String) updateData.get("status"));
            }
            if (updateData.containsKey("categoryId")) {
                item.setCategoryId(((Number) updateData.get("categoryId")).longValue());
            }
            if (updateData.containsKey("contactName")) {
                item.setContactName((String) updateData.get("contactName"));
            }
            if (updateData.containsKey("contactPhone")) {
                item.setContactPhone((String) updateData.get("contactPhone"));
            }
            if (updateData.containsKey("isUrgent")) {
                item.setIsUrgent((Integer) updateData.get("isUrgent"));
            }
            
            item.setUpdatedTime(LocalDateTime.now());
            
            // 保存更新
            Item updatedItem = itemRepository.save(item);
            log.info("✓ 更新物品成功，ID: {}", id);
            
            return updatedItem;
            
        } catch (Exception e) {
            log.error("更新物品失败", e);
            throw new RuntimeException("更新失败：" + e.getMessage(), e);
        }
    }
}
