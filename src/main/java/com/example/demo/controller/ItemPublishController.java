package com.example.demo.controller;

import com.example.demo.dto.Result;
import com.example.demo.entity.Item;
import com.example.demo.entity.ItemImage;
import com.example.demo.entity.User;
import com.example.demo.repository.ItemImageRepository;
import com.example.demo.repository.ItemRepository;
import com.example.demo.service.ItemService;
import com.example.demo.util.FileUploadUtil;
import com.example.demo.util.ThumbnailUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpSession;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 物品发布控制器
 */
@Slf4j
@RestController
@RequestMapping("/item")
@RequiredArgsConstructor
public class ItemPublishController {
    
    private final ItemRepository itemRepository;
    private final ItemImageRepository itemImageRepository;
    private final ItemService itemService;
    
    @Value("${file.upload.path:./uploads/}")
    private String uploadPath;
    
    /**
     * 上传图片
     * @param file 上传的文件
     * @param session Session
     * @return 上传结果
     */
    @PostMapping("/upload")
    @ResponseBody
    public Result<Map<String, Object>> uploadImage(@RequestParam("file") MultipartFile file,
                                                    HttpSession session) {
        // 检查用户是否登录
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return Result.error(401, "请先登录");
        }
        
        try {
            // 验证文件
            FileUploadUtil.ValidationResult validation = FileUploadUtil.validateFile(file);
            if (!validation.isSuccess()) {
                return Result.error(validation.getMessage());
            }
            
            // 生成保存路径（按日期分目录）
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");
            String datePath = sdf.format(new Date());
            String saveDir = getAbsoluteUploadPath() + datePath + "/";
            
            // 确保目录存在
            File dir = new File(saveDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            // 保存文件
            String uniqueFilename = FileUploadUtil.saveFile(file, saveDir);
            String relativePath = datePath + "/" + uniqueFilename;
            String imageUrl = "/uploads/" + relativePath.replace("\\", "/");
            
            // 生成缩略图
            String thumbnailUrl = null;
            try {
                String thumbnailFilename = "thumb_" + uniqueFilename;
                String thumbnailPath = saveDir + thumbnailFilename;
                boolean success = ThumbnailUtil.generateThumbnail(
                    new File(saveDir + uniqueFilename), 
                    thumbnailPath
                );
                
                if (success) {
                    String thumbnailRelativePath = datePath + "/" + thumbnailFilename;
                    thumbnailUrl = "/uploads/" + thumbnailRelativePath.replace("\\", "/");
                    log.info("✓ 缩略图生成成功：{}", thumbnailUrl);
                }
            } catch (Exception e) {
                log.warn("生成缩略图失败，但不影响主流程：{}", e.getMessage());
            }
            
            // 返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("url", imageUrl);
            result.put("thumbnailUrl", thumbnailUrl);
            result.put("filename", uniqueFilename);
            result.put("size", file.getSize());
            
            log.info("✓ 图片上传成功：{} | 大小：{} bytes | 用户：{}", 
                    imageUrl, file.getSize(), currentUser.getStudentId());
            
            return Result.success(result);
            
        } catch (IOException e) {
            log.error("图片上传失败", e);
            return Result.error("上传失败：" + e.getMessage());
        }
    }
    
    /**
     * 批量上传图片
     * @param files 上传的文件数组
     * @param session Session
     * @return 上传结果
     */
    @PostMapping("/upload/batch")
    @ResponseBody
    public Result<List<Map<String, Object>>> uploadBatch(@RequestParam("files") MultipartFile[] files,
                                                          HttpSession session) {
        // 检查用户是否登录
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return Result.error(401, "请先登录");
        }
        
        // 限制最多 5 张
        if (files.length > 5) {
            return Result.error("最多只能上传 5 张图片");
        }
        
        List<Map<String, Object>> results = new ArrayList<>();
        
        try {
            for (MultipartFile file : files) {
                if (file.isEmpty()) {
                    continue;
                }
                
                // 验证文件
                FileUploadUtil.ValidationResult validation = FileUploadUtil.validateFile(file);
                if (!validation.isSuccess()) {
                    Map<String, Object> errorResult = new HashMap<>();
                    errorResult.put("error", validation.getMessage());
                    errorResult.put("filename", file.getOriginalFilename());
                    results.add(errorResult);
                    continue;
                }
                
                // 生成保存路径
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");
                String datePath = sdf.format(new Date());
                String saveDir = getAbsoluteUploadPath() + datePath + "/";
                
                // 确保目录存在
                File dir = new File(saveDir);
                if (!dir.exists()) {
                    dir.mkdirs();
                }
                
                // 保存文件
                String uniqueFilename = FileUploadUtil.saveFile(file, saveDir);
                String relativePath = datePath + "/" + uniqueFilename;
                String imageUrl = "/uploads/" + relativePath.replace("\\", "/");
                
                // 生成缩略图
                String thumbnailUrl = null;
                try {
                    String thumbnailFilename = "thumb_" + uniqueFilename;
                    String thumbnailPath = saveDir + thumbnailFilename;
                    boolean success = ThumbnailUtil.generateThumbnail(
                        new File(saveDir + uniqueFilename), 
                        thumbnailPath
                    );
                    
                    if (success) {
                        String thumbnailRelativePath = datePath + "/" + thumbnailFilename;
                        thumbnailUrl = "/uploads/" + thumbnailRelativePath.replace("\\", "/");
                    }
                } catch (Exception e) {
                    log.warn("生成缩略图失败：{}", e.getMessage());
                }
                
                // 添加到结果列表
                Map<String, Object> result = new HashMap<>();
                result.put("url", imageUrl);
                result.put("thumbnailUrl", thumbnailUrl);
                result.put("filename", uniqueFilename);
                result.put("size", file.getSize());
                results.add(result);
            }
            
            log.info("✓ 批量上传成功：共 {} 张，成功 {} 张 | 用户：{}", 
                    files.length, results.size(), currentUser.getStudentId());
            
            return Result.success(results);
            
        } catch (IOException e) {
            log.error("批量上传失败", e);
            return Result.error("上传失败：" + e.getMessage());
        }
    }
    
    /**
     * 删除图片
     * @param imageUrl 图片 URL
     * @param session Session
     * @return 删除结果
     */
    @DeleteMapping("/image/delete")
    @ResponseBody
    public Result<Void> deleteImage(@RequestParam String imageUrl,
                                     HttpSession session) {
        // 检查用户是否登录
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return Result.error(401, "请先登录");
        }
        
        try {
            // 从 URL 转换为文件路径
            String filePath = getAbsoluteUploadPath() + imageUrl.replace("/uploads/", "");
            File file = new File(filePath);
            
            if (file.exists()) {
                // 删除原图
                if (file.delete()) {
                    log.info("✓ 图片删除成功：{}", filePath);
                    
                    // 尝试删除缩略图
                    String thumbnailPath = file.getParent() + "/thumb_" + file.getName();
                    File thumbFile = new File(thumbnailPath);
                    if (thumbFile.exists()) {
                        thumbFile.delete();
                        log.info("✓ 缩略图删除成功：{}", thumbnailPath);
                    }
                    
                    return Result.success(null);
                } else {
                    return Result.error("删除失败");
                }
            } else {
                return Result.error("文件不存在");
            }
            
        } catch (Exception e) {
            log.error("删除图片失败", e);
            return Result.error("删除失败：" + e.getMessage());
        }
    }
    
    /**
     * 发布物品
     * @param formData 表单数据
     * @param session Session
     * @return 发布结果
     */
    @PostMapping("/api/publish")
    @ResponseBody
    public Result<Item> publishItem(@RequestBody Map<String, Object> formData,
                                     HttpSession session) {
        // 检查用户是否登录
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return Result.error(401, "请先登录");
        }
        
        try {
            // 1. 构建物品对象
            Item item = new Item();
            item.setTitle((String) formData.get("title"));
            item.setDescription((String) formData.get("description"));
            item.setCategoryId(((Number) formData.get("categoryId")).longValue());
            item.setType((String) formData.get("type"));
            item.setLocation((String) formData.get("location"));
            item.setLostTime(LocalDateTime.parse((String) formData.get("lostTime")));
            item.setContactName((String) formData.get("contactName"));
            item.setContactPhone((String) formData.get("contactPhone"));
            item.setContactQq((String) formData.get("contactQq"));
            item.setIsUrgent((Integer) formData.get("isUrgent"));
            item.setPublisherId(currentUser.getId());
            
            // 2. 处理图片列表
            List<Map<String, String>> images = (List<Map<String, String>>) formData.get("images");
            List<String> imageUrls = new ArrayList<>();
            if (images != null) {
                for (Map<String, String> img : images) {
                    String url = img.get("url");
                    String thumbnailUrl = img.get("thumbnailUrl");
                    imageUrls.add(url + "|" + thumbnailUrl);
                }
            }
            
            // 3. 处理标签列表
            List<String> tags = (List<String>) formData.get("tags");
            
            // 4. 调用 Service 发布物品
            Item savedItem = itemService.publishItem(item, imageUrls, tags);
            
            log.info("✓ 物品发布成功，ID: {}, 用户：{}", 
                    savedItem.getId(), currentUser.getStudentId());
            
            return Result.success(savedItem);
            
        } catch (Exception e) {
            log.error("发布物品失败", e);
            return Result.error("发布失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取我的物品列表（API）
     * @param type 类型（LOST/FOUND/ALL）
     * @param session Session
     * @return 物品列表
     */
    @GetMapping("/my/list")
    @ResponseBody
    public Result<List<Map<String, Object>>> getMyItemList(@RequestParam(required = false) String type,
                                          HttpSession session) {
        try {
            List<Item> items;
            
            if (type == null || "ALL".equalsIgnoreCase(type)) {
                // 获取所有物品
                items = itemRepository.findAllByOrderByCreatedTimeDesc(
                    org.springframework.data.domain.PageRequest.of(0, 20)
                ).getContent();
            } else {
                // 按类型获取
                items = itemRepository.findByTypeOrderByCreatedTimeDesc(
                    type,
                    org.springframework.data.domain.PageRequest.of(0, 20)
                ).getContent();
            }
            
            // 为每个物品添加图片信息
            List<Map<String, Object>> result = new ArrayList<>();
            for (Item item : items) {
                Map<String, Object> itemMap = new HashMap<>();
                itemMap.put("id", item.getId());
                itemMap.put("title", item.getTitle());
                itemMap.put("description", item.getDescription());
                itemMap.put("type", item.getType());
                itemMap.put("location", item.getLocation());
                itemMap.put("status", item.getStatus());
                itemMap.put("publisherId", item.getPublisherId());
                itemMap.put("viewCount", item.getViewCount());
                itemMap.put("isUrgent", item.getIsUrgent());
                itemMap.put("createdTime", item.getCreatedTime());
                itemMap.put("updatedTime", item.getUpdatedTime());
                
                // 获取图片列表
                List<ItemImage> images = itemImageRepository.findByItemIdOrderBySortOrder(item.getId());
                List<String> imageUrls = new ArrayList<>();
                for (ItemImage image : images) {
                    imageUrls.add(image.getImageUrl());
                }
                itemMap.put("images", imageUrls);
                
                result.add(itemMap);
            }
            
            log.info("获取物品列表成功，共 {} 条", result.size());
            return Result.success(result);
            
        } catch (Exception e) {
            log.error("获取物品列表失败", e);
            return Result.error("获取失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取绝对上传路径
     */
    private String getAbsoluteUploadPath() {
        File file = new File(uploadPath);
        if (!file.isAbsolute()) {
            file = new File(System.getProperty("user.dir"), uploadPath);
        }
        String path = file.getAbsolutePath();
        // 确保路径以/结尾
        if (!path.endsWith("/") && !path.endsWith("\\")) {
            path += File.separator;
        }
        return path;
    }
}
