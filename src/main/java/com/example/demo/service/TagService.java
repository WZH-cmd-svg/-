package com.example.demo.service;

import com.example.demo.entity.Tag;
import com.example.demo.repository.ItemTagRepository;
import com.example.demo.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 标签服务类
 * 
 * @author Senior Full Stack Developer
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TagService {
    
    private final TagRepository tagRepository;
    private final ItemTagRepository itemTagRepository;
    
    /**
     * 获取热门标签（前 20 个）
     * 
     * @return 热门标签列表
     */
    public List<Tag> getHotTags() {
        Pageable pageable = PageRequest.of(0, 20);
        return tagRepository.findByIsHotOrderByUsageCountDesc(1, pageable);
    }
    
    /**
     * 获取所有标签（按使用次数排序，前 50 个）
     * 
     * @return 标签列表
     */
    public List<Tag> getAllTags() {
        Pageable pageable = PageRequest.of(0, 50);
        return tagRepository.findAllOrderByUsageCountDesc(pageable);
    }
    
    /**
     * 根据名称查找标签
     * 
     * @param name 标签名称
     * @return 标签信息
     */
    public Tag findByName(String name) {
        return tagRepository.findByNameOrNull(name);
    }
    
    /**
     * 检查标签是否存在
     * 
     * @param name 标签名称
     * @return true-存在，false-不存在
     */
    public boolean existsTag(String name) {
        return tagRepository.existsByName(name);
    }
    
    /**
     * 创建标签（如果不存在）
     * 
     * @param name 标签名称
     * @return 标签对象
     */
    @Transactional
    public Tag createTagIfNotExists(String name) {
        // 先查找是否已存在
        Tag existingTag = tagRepository.findByNameOrNull(name.trim());
        if (existingTag != null) {
            return existingTag;
        }
        
        // 创建新标签
        Tag newTag = new Tag();
        newTag.setName(name.trim());
        newTag.setUsageCount(0);
        newTag.setIsHot(0);
        
        return tagRepository.save(newTag);
    }
    
    /**
     * 增加标签使用次数
     * 
     * @param tagName 标签名称
     */
    @Transactional
    public void increaseTagUsage(String tagName) {
        Tag tag = tagRepository.findByName(tagName.trim()).orElse(null);
        if (tag != null) {
            tag.setUsageCount(tag.getUsageCount() + 1);
            tagRepository.save(tag);
        }
    }
    
    /**
     * 批量增加标签使用次数
     * 
     * @param tagNames 标签名称列表
     */
    @Transactional
    public void increaseTagsUsage(List<String> tagNames) {
        if (tagNames == null || tagNames.isEmpty()) {
            return;
        }
        
        for (String tagName : tagNames) {
            increaseTagUsage(tagName);
        }
    }
    
    /**
     * 设置热门标签
     * 
     * @param tagName 标签名称
     * @param isHot 是否热门
     */
    @Transactional
    public void setHotTag(String tagName, boolean isHot) {
        Tag tag = tagRepository.findByName(tagName.trim()).orElse(null);
        if (tag != null) {
            tag.setIsHot(isHot ? 1 : 0);
            tagRepository.save(tag);
        }
    }
    
    /**
     * 更新标签
     * 
     * @param tagName 原标签名
     * @param newName 新标签名
     * @return 更新后的标签
     */
    @Transactional
    public Tag updateTag(String tagName, String newName) {
        Tag tag = tagRepository.findByName(tagName.trim()).orElse(null);
        if (tag == null) {
            throw new RuntimeException("标签不存在");
        }
        
        // 检查新名称是否已存在
        java.util.Optional<Tag> existingTagOpt = tagRepository.findByName(newName.trim());
        if (existingTagOpt.isPresent() && !existingTagOpt.get().getId().equals(tag.getId())) {
            throw new RuntimeException("新标签名已存在");
        }
        
        tag.setName(newName.trim());
        return tagRepository.save(tag);
    }
    @Transactional
    public void mergeTags(String sourceTagName, String targetTagName) {
        Tag sourceTag = tagRepository.findByName(sourceTagName.trim()).orElse(null);
        Tag targetTag = tagRepository.findByName(targetTagName.trim()).orElse(null);
        
        if (sourceTag == null || targetTag == null) {
            throw new RuntimeException("标签不存在");
        }
        
        if (sourceTag.getId().equals(targetTag.getId())) {
            throw new RuntimeException("不能合并相同的标签");
        }
        
        // 更新 item_tags 表中所有使用该标签的记录
        itemTagRepository.updateTagId(sourceTag.getId(), targetTag.getId());
        
        // 删除源标签
        tagRepository.delete(sourceTag);
    }
    
    /**
     * 删除标签
     * 
     * @param tagName 标签名称
     */
    @Transactional
    public void deleteTag(String tagName) {
        Tag tag = tagRepository.findByName(tagName.trim()).orElse(null);
        if (tag == null) {
            throw new RuntimeException("标签不存在");
        }
        
        // 检查是否有物品使用该标签
        long count = itemTagRepository.countByTagId(tag.getId());
        if (count > 0) {
            throw new RuntimeException("该标签被 " + count + " 个物品使用，无法删除");
        }
        
        tagRepository.delete(tag);
    }
}
