package com.example.demo.service;

import com.example.demo.dto.PageResult;
import com.example.demo.entity.Item;
import com.example.demo.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 管理员物品服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminItemService {
    
    private final ItemRepository itemRepository;
    
    /**
     * 获取物品列表
     */
    public PageResult<Item> getItemList(int page, int size, String keyword, String type, String status) {
        try {
            // 确保 page 不小于 1
            int validPage = Math.max(0, page - 1);
            PageRequest pageRequest = PageRequest.of(
                validPage, 
                size, 
                Sort.by(Sort.Direction.DESC, "createdTime")
            );
            
            Page<Item> itemPage;
            
            if (keyword != null && !keyword.isEmpty()) {
                // 按关键词搜索
                itemPage = itemRepository.findByKeyword("%" + keyword + "%", pageRequest);
            } else if (type != null && !type.isEmpty() && !"all".equals(type)) {
                // 按类型筛选
                itemPage = itemRepository.findByType(type, pageRequest);
            } else if (status != null && !status.isEmpty() && !"all".equals(status)) {
                // 按状态筛选
                itemPage = itemRepository.findByStatus(status, pageRequest);
            } else {
                // 获取全部
                itemPage = itemRepository.findAll(pageRequest);
            }
            
            PageResult<Item> result = new PageResult<>(
                itemPage.getNumber() + 1,
                itemPage.getSize(),
                itemPage.getTotalElements(),
                itemPage.getContent()
            );
            
            log.info("获取物品列表成功，总数：{}", result.getTotal());
            return result;
            
        } catch (Exception e) {
            log.error("获取物品列表失败", e);
            throw new RuntimeException("获取失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 获取物品详情
     */
    public Item getItemDetail(Long itemId) {
        try {
            Item item = itemRepository.findById(itemId)
                    .orElseThrow(() -> new RuntimeException("物品不存在"));
            log.info("获取物品详情成功，ID: {}", itemId);
            return item;
            
        } catch (Exception e) {
            log.error("获取物品详情失败", e);
            throw new RuntimeException("获取失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 下架/恢复物品
     */
    @Transactional(rollbackFor = Exception.class)
    public Item toggleItemStatus(Long itemId) {
        try {
            Item item = itemRepository.findById(itemId)
                    .orElseThrow(() -> new RuntimeException("物品不存在"));
            
            // 切换状态：PUBLISHED <-> HIDDEN
            if ("PUBLISHED".equals(item.getStatus())) {
                item.setStatus("HIDDEN");
                log.info("✓ 物品已下架，ID: {}", itemId);
            } else {
                item.setStatus("PUBLISHED");
                log.info("✓ 物品已恢复，ID: {}", itemId);
            }
            
            return itemRepository.save(item);
            
        } catch (Exception e) {
            log.error("切换物品状态失败", e);
            throw new RuntimeException("操作失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 删除物品
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteItem(Long itemId) {
        try {
            Item item = itemRepository.findById(itemId)
                    .orElseThrow(() -> new RuntimeException("物品不存在"));
            
            itemRepository.delete(item);
            log.info("✓ 物品已删除，ID: {}", itemId);
            
        } catch (Exception e) {
            log.error("删除物品失败", e);
            throw new RuntimeException("删除失败：" + e.getMessage(), e);
        }
    }
}
