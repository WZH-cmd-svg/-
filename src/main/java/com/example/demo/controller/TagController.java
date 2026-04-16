package com.example.demo.controller;

import com.example.demo.dto.Result;
import com.example.demo.entity.Tag;
import com.example.demo.service.TagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 标签管理控制器
 * 
 * @author Senior Full Stack Developer
 * @version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/tag/api")
@RequiredArgsConstructor
public class TagController {
    
    private final TagService tagService;
    
    /**
     * 获取热门标签
     */
    @GetMapping("/hot")
    public Result<List<Tag>> getHotTags() {
        List<Tag> tags = tagService.getHotTags();
        log.info("获取热门标签，共 {} 个", tags.size());
        return Result.success(tags);
    }
    
    /**
     * 获取所有标签
     */
    @GetMapping("/list")
    public Result<List<Tag>> getAllTags() {
        List<Tag> tags = tagService.getAllTags();
        log.info("获取所有标签，共 {} 个", tags.size());
        return Result.success(tags);
    }
    
    /**
     * 根据名称查找标签
     */
    @GetMapping("/search")
    public Result<List<Tag>> searchTags(@RequestParam String keyword) {
        List<Tag> allTags = tagService.getAllTags();
        // 前端过滤包含关键词的标签
        List<Tag> filteredTags = allTags.stream()
                .filter(tag -> tag.getName().toLowerCase().contains(keyword.toLowerCase()))
                .limit(20)
                .toList();
        log.info("搜索标签 '{}', 找到 {} 个", keyword, filteredTags.size());
        return Result.success(filteredTags);
    }
    
    /**
     * 检查标签是否存在
     */
    @GetMapping("/exists")
    public Result<Map<String, Boolean>> existsTag(@RequestParam String name) {
        boolean exists = tagService.existsTag(name);
        Map<String, Boolean> data = new HashMap<>();
        data.put("exists", exists);
        return Result.success(data);
    }
    
    /**
     * 创建标签
     */
    @PostMapping("/create")
    public Result<Tag> createTag(@RequestBody Map<String, String> request) {
        try {
            String tagName = request.get("name");
            if (tagName == null || tagName.trim().isEmpty()) {
                return Result.error("标签名称不能为空");
            }
            
            Tag tag = tagService.createTagIfNotExists(tagName);
            log.info("创建标签成功：{}", tag.getName());
            return Result.success(tag);
        } catch (Exception e) {
            log.error("创建标签失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 增加标签使用次数
     */
    @PostMapping("/increase-usage")
    public Result<Void> increaseTagUsage(@RequestBody Map<String, String> request) {
        try {
            String tagName = request.get("name");
            if (tagName == null || tagName.trim().isEmpty()) {
                return Result.error("标签名称不能为空");
            }
            
            tagService.increaseTagUsage(tagName);
            log.info("增加标签使用次数：{}", tagName);
            return Result.success(null);
        } catch (Exception e) {
            log.error("增加标签使用次数失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 批量增加标签使用次数
     */
    @PostMapping("/increase-usages")
    public Result<Void> increaseTagsUsage(@RequestBody Map<String, List<String>> request) {
        try {
            List<String> tagNames = request.get("names");
            if (tagNames == null || tagNames.isEmpty()) {
                return Result.error("标签名称列表不能为空");
            }
            
            tagService.increaseTagsUsage(tagNames);
            log.info("批量增加标签使用次数，共 {} 个", tagNames.size());
            return Result.success(null);
        } catch (Exception e) {
            log.error("批量增加标签使用次数失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 设置热门标签
     */
    @PutMapping("/set-hot")
    public Result<Void> setHotTag(@RequestBody Map<String, Object> request) {
        try {
            String tagName = (String) request.get("name");
            Boolean isHot = (Boolean) request.get("isHot");
            
            if (tagName == null || tagName.trim().isEmpty()) {
                return Result.error("标签名称不能为空");
            }
            
            tagService.setHotTag(tagName, isHot);
            log.info("设置热门标签：{} = {}", tagName, isHot);
            return Result.success(null);
        } catch (Exception e) {
            log.error("设置热门标签失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新标签
     */
    @PutMapping("/update/{oldName}")
    public Result<Tag> updateTag(@PathVariable String oldName,
                                 @RequestBody Map<String, String> request) {
        try {
            String newName = request.get("newName");
            if (newName == null || newName.trim().isEmpty()) {
                return Result.error("新标签名不能为空");
            }
            
            Tag tag = tagService.updateTag(oldName, newName);
            log.info("更新标签成功：{} -> {}", oldName, tag.getName());
            return Result.success(tag);
        } catch (Exception e) {
            log.error("更新标签失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 合并标签
     */
    @PostMapping("/merge")
    public Result<Void> mergeTags(@RequestBody Map<String, String> request) {
        try {
            String sourceName = request.get("source");
            String targetName = request.get("target");
            
            if (sourceName == null || sourceName.trim().isEmpty() ||
                targetName == null || targetName.trim().isEmpty()) {
                return Result.error("标签名称不能为空");
            }
            
            tagService.mergeTags(sourceName, targetName);
            log.info("合并标签成功：{} -> {}", sourceName, targetName);
            return Result.success(null);
        } catch (Exception e) {
            log.error("合并标签失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 删除标签
     */
    @DeleteMapping("/delete/{name}")
    public Result<Void> deleteTag(@PathVariable String name) {
        try {
            tagService.deleteTag(name);
            log.info("删除标签成功：{}", name);
            return Result.success(null);
        } catch (Exception e) {
            log.error("删除标签失败", e);
            return Result.error(e.getMessage());
        }
    }
}
