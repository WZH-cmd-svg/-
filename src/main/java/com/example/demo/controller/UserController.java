package com.example.demo.controller;

import com.example.demo.dto.PageResult;
import com.example.demo.dto.Result;
import com.example.demo.dto.user.ChangePasswordDTO;
import com.example.demo.dto.user.LoginDTO;
import com.example.demo.dto.user.ProfileUpdateDTO;
import com.example.demo.dto.user.RegisterDTO;
import com.example.demo.dto.user.UserDTO;
import com.example.demo.entity.Claim;
import com.example.demo.entity.Item;
import com.example.demo.entity.ItemImage;
import com.example.demo.entity.User;
import com.example.demo.repository.ItemImageRepository;
import com.example.demo.repository.ItemRepository;
import com.example.demo.service.ClaimService;
import com.example.demo.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 用户控制器
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    private final ClaimService claimService;
    private final ItemRepository itemRepository;
    private final ItemImageRepository itemImageRepository;
    
    /**
     * 在线用户 Session 映射表 - 用于防止重复登录
     * Key: studentId (学号/工号)
     * Value: HttpSession
     */
    private static final ConcurrentHashMap<String, HttpSession> ONLINE_USERS = new ConcurrentHashMap<>();
    
    /**
     * 用户注册
     */
    @PostMapping("/user/api/register")
    @ResponseBody
    public Result<User> register(@Valid @RequestBody RegisterDTO dto) {
        try {
            User user = userService.register(dto);
            log.info("用户注册成功：{}", user.getStudentId());
            return Result.success(user);
        } catch (Exception e) {
            log.error("用户注册失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 用户登录
     */
    @PostMapping("/user/api/login")
    @ResponseBody
    public Result<User> login(@Valid @RequestBody LoginDTO dto, 
                              HttpSession session) {
        try {
            User user = userService.login(dto);
            
            // 检查是否已在其他地方登录（防止重复登录）
            HttpSession oldSession = ONLINE_USERS.get(user.getStudentId());
            if (oldSession != null && !oldSession.equals(session)) {
                // 使旧会话失效
                try {
                    oldSession.removeAttribute("currentUser");
                    log.info("检测到重复登录，已使旧会话失效 - 用户：{}", user.getStudentId());
                } catch (Exception e) {
                    log.warn("使旧会话失效时发生异常：{}", e.getMessage());
                }
            }
            
            // 将用户信息存入 Session
            session.setAttribute("currentUser", user);
            session.setAttribute("loginTime", System.currentTimeMillis());
            session.setMaxInactiveInterval(1800); // 30 分钟超时
            
            // 记录在线用户
            ONLINE_USERS.put(user.getStudentId(), session);
            
            log.info("✓ 用户登录成功：{} | SessionID: {} | IP: {} | Role: {}", 
                    user.getStudentId(), session.getId(), getSessionIp(session), user.getRole());
            return Result.success(user);
        } catch (Exception e) {
            log.error("用户登录失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 用户登出
     */
    @PostMapping("/user/api/logout")
    @ResponseBody
    public Result<Void> logout(HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser != null) {
            // 从在线用户映射中移除
            ONLINE_USERS.remove(currentUser.getStudentId());
            log.info("✓ 用户登出：{}", currentUser.getStudentId());
        }
        
        // 销毁 Session
        session.invalidate();
        
        return Result.success(null);
    }
    
    /**
     * 检查学号是否存在
     */
    @GetMapping("/user/api/check-student-id")
    @ResponseBody
    public Result<Boolean> checkStudentId(@RequestParam String studentId) {
        boolean exists = userService.existsByStudentId(studentId);
        return Result.success(!exists); // true 表示可用，false 表示已存在
    }
    
    /**
     * 个人中心页面
     */
    @GetMapping("/profile")
    public String profile() {
        return "profile";
    }
    
    /**
     * 收藏夹页面
     */
    @GetMapping("/favorites")
    public String favorites() {
        return "favorites";
    }
    
    /**
     * 获取当前用户信息（带 Session 超时检测）
     */
    @GetMapping("/user/api/info")
    @ResponseBody
    public Result<UserDTO> getUserInfo(HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return Result.error(401, "请先登录");
        }
        
        // 检查 Session 是否超时（额外检查）
        Long loginTime = (Long) session.getAttribute("loginTime");
        if (loginTime != null) {
            long currentTime = System.currentTimeMillis();
            long inactiveTime = (currentTime - loginTime) / 1000 / 60; // 分钟
            
            // 如果超过 25 分钟没有活动，提醒用户即将超时
            if (inactiveTime > 25) {
                log.info("⚠️ 用户 Session 即将超时：{} - 已空闲 {} 分钟", 
                        currentUser.getStudentId(), inactiveTime);
            }
        }
        
        UserDTO userDTO = userService.getUserProfile(currentUser.getId());
        return Result.success(userDTO);
    }
    
    /**
     * 更新个人资料（带 Session 刷新）
     */
    @PostMapping("/user/api/update")
    @ResponseBody
    public Result<UserDTO> updateProfile(@Valid @RequestBody ProfileUpdateDTO dto, 
                                         HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return Result.error(401, "请先登录");
        }
        
        try {
            User updatedUser = userService.updateProfile(currentUser.getId(), dto);
            // 更新 Session 中的用户信息
            session.setAttribute("currentUser", updatedUser);
            session.setAttribute("loginTime", System.currentTimeMillis()); // 刷新 Session 时间
            
            UserDTO userDTO = new UserDTO();
            userDTO.setId(updatedUser.getId());
            userDTO.setStudentId(updatedUser.getStudentId());
            userDTO.setName(updatedUser.getName());
            userDTO.setPhone(updatedUser.getPhone());
            userDTO.setEmail(updatedUser.getEmail());
            userDTO.setDepartment(updatedUser.getDepartment());
            userDTO.setNickname(updatedUser.getNickname());
            userDTO.setRole(updatedUser.getRole().name());
            userDTO.setStatus(updatedUser.getStatus());
            userDTO.setAvatar(updatedUser.getAvatar());
            userDTO.setCreditScore(updatedUser.getCreditScore());
            
            log.info("✓ 用户资料更新成功：{}", updatedUser.getStudentId());
            return Result.success(userDTO);
        } catch (Exception e) {
            log.error("更新资料失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 修改密码（带 Session 刷新）
     */
    @PostMapping("/user/api/change-password")
    @ResponseBody
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordDTO dto,
                                       HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return Result.error(401, "请先登录");
        }
        
        try {
            userService.changePassword(currentUser.getId(), dto);
            session.setAttribute("loginTime", System.currentTimeMillis()); // 刷新 Session 时间
            log.info("✓ 用户密码修改成功：{}", currentUser.getStudentId());
            return Result.success(null);
        } catch (Exception e) {
            log.error("修改密码失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 我的发布（带 Session 刷新）
     */
    @GetMapping("/user/api/my-items")
    @ResponseBody
    public Result<PageResult<Map<String, Object>>> getMyItems(@RequestParam(defaultValue = "1") Integer page,
                                               @RequestParam(defaultValue = "10") Integer size,
                                               @RequestParam(required = false) String status,
                                               HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return Result.error(401, "请先登录");
        }
        
        session.setAttribute("loginTime", System.currentTimeMillis());
        
        try {
            Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdTime"));
            Page<Item> itemPage;
            
            if (status == null || status.isEmpty()) {
                // 查询所有
                itemPage = itemRepository.findByPublisherIdOrderByCreatedTimeDesc(currentUser.getId(), pageable);
            } else {
                // 按状态查询
                itemPage = itemRepository.findByPublisherIdAndStatusOrderByCreatedTimeDesc(currentUser.getId(), status, pageable);
            }
            
            // 转换为带图片信息的 Map
            List<Map<String, Object>> itemsWithImages = new ArrayList<>();
            for (Item item : itemPage.getContent()) {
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
                itemMap.put("updatedTime", item.getUpdatedTime());
                itemMap.put("contactName", item.getContactName());
                itemMap.put("contactPhone", item.getContactPhone());
                
                // 获取图片
                List<ItemImage> images = itemImageRepository.findByItemIdOrderBySortOrder(item.getId());
                List<String> imageUrls = new ArrayList<>();
                for (ItemImage image : images) {
                    imageUrls.add(image.getImageUrl());
                }
                itemMap.put("images", imageUrls);
                
                itemsWithImages.add(itemMap);
            }
            
            PageResult<Map<String, Object>> result = new PageResult<>(
                itemPage.getNumber() + 1,
                itemPage.getSize(),
                itemPage.getTotalElements(),
                itemsWithImages
            );
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取我的发布失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 我的认领（带 Session 刷新）
     */
    @GetMapping("/user/api/my-claims")
    @ResponseBody
    public Result<PageResult<Map<String, Object>>> getMyClaims(@RequestParam(defaultValue = "1") Integer page,
                                                    @RequestParam(defaultValue = "10") Integer size,
                                                    @RequestParam(required = false) String status,
                                                    HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return Result.error(401, "请先登录");
        }
            
        session.setAttribute("loginTime", System.currentTimeMillis()); // 刷新 Session 时间
            
        try {
            // 调用 ClaimService 获取认领记录
            PageResult<Map<String, Object>> result = claimService.getMyClaims(
                currentUser.getId(), 
                page != null ? page : 1, 
                size != null ? size : 10, 
                status
            );
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取我的认领失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 我的发布统计
     */
    @GetMapping("/user/api/my-items/statistics")
    @ResponseBody
    public Result<Map<String, Long>> getMyItemsStatistics(HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return Result.error(401, "请先登录");
        }
        
        try {
            // 查询所有物品（不分页，获取全部）
            List<Item> allItems = itemRepository.findAllByPublisherId(currentUser.getId());
            
            long total = allItems.size();
            long published = allItems.stream().filter(i -> "PUBLISHED".equals(i.getStatus())).count();
            long claimed = allItems.stream().filter(i -> "CLAIMED".equals(i.getStatus())).count();
            long pending = allItems.stream().filter(i -> "PENDING".equals(i.getStatus())).count();
            
            Map<String, Long> stats = new java.util.HashMap<>();
            stats.put("total", total);
            stats.put("published", published);
            stats.put("claimed", claimed);
            stats.put("pending", pending);
            
            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取统计数据失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取 Session 对应的 IP 地址
     */
    private String getSessionIp(HttpSession session) {
        try {
            javax.servlet.http.HttpServletRequest request = 
                ((org.springframework.web.context.request.ServletRequestAttributes) 
                org.springframework.web.context.request.RequestContextHolder.getRequestAttributes())
                .getRequest();
            return request.getRemoteAddr();
        } catch (Exception e) {
            return "unknown";
        }
    }
    
    /**
     * 上传头像
     */
    @PostMapping("/user/api/upload-avatar")
    @ResponseBody
    public Result<String> uploadAvatar(@RequestParam("avatar") MultipartFile file,
                                       HttpSession session) {
        try {
            User currentUser = (User) session.getAttribute("currentUser");
            if (currentUser == null) {
                return Result.error(401, "请先登录");
            }
            
            // 验证文件
            if (file.isEmpty()) {
                return Result.error("请选择要上传的文件");
            }
            
            if (!file.getContentType().startsWith("image/")) {
                return Result.error("只能上传图片文件");
            }
            
            if (file.getSize() > 2 * 1024 * 1024) {
                return Result.error("图片大小不能超过 2MB");
            }
            
            // 生成文件名
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null ? 
                originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
            String filename = UUID.randomUUID().toString() + extension;
            
            // 保存文件
            Path uploadDir = Paths.get("uploads/avatar");
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }
            
            Path filePath = uploadDir.resolve(filename);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            
            // 生成访问 URL
            String avatarUrl = "/uploads/avatar/" + filename;
            
            // 更新用户头像
            currentUser.setAvatar(avatarUrl);
            
            // 创建 DTO 并更新
            com.example.demo.dto.user.ProfileUpdateDTO updateDTO = 
                new com.example.demo.dto.user.ProfileUpdateDTO();
            updateDTO.setAvatar(avatarUrl);
            userService.updateProfile(currentUser.getId(), updateDTO);
            
            // 更新 Session 中的用户信息
            session.setAttribute("currentUser", currentUser);
            
            log.info("✓ 用户头像上传成功：{}, URL: {}", currentUser.getStudentId(), avatarUrl);
            return Result.success(avatarUrl);
            
        } catch (IOException e) {
            log.error("头像上传失败", e);
            return Result.error("上传失败：" + e.getMessage());
        }
    }
    
    /**
     * 访问头像图片
     */
    @GetMapping("/uploads/avatar/{filename}")
    @ResponseBody
    public ResponseEntity<Resource> getAvatar(@PathVariable String filename) {
        try {
            Path filePath = Paths.get("uploads/avatar").resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            
            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.notFound().build();
            }
            
            return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(resource);
                
        } catch (MalformedURLException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
