package com.example.demo.controller;

import com.example.demo.dto.Result;
import com.example.demo.entity.User;
import com.example.demo.service.FavoriteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;

/**
 * 收藏控制器
 */
@Slf4j
@RestController
@RequestMapping("/favorite/api")
@RequiredArgsConstructor
public class FavoriteController {
    
    private final FavoriteService favoriteService;
    
    /**
     * 添加收藏
     */
    @PostMapping("/add")
    public Result<Map<String, Object>> addFavorite(@RequestParam Long itemId,
                                                    HttpSession session) {
        try {
            User currentUser = (User) session.getAttribute("currentUser");
            if (currentUser == null) {
                return Result.error(401, "请先登录");
            }
            
            Map<String, Object> result = favoriteService.addFavorite(currentUser.getId(), itemId);
            
            if ((Boolean) result.get("success")) {
                return Result.success(result);
            } else {
                return Result.error(400, (String) result.get("message"));
            }
            
        } catch (Exception e) {
            log.error("添加收藏失败", e);
            return Result.error("收藏失败：" + e.getMessage());
        }
    }
    
    /**
     * 取消收藏
     */
    @PostMapping("/remove")
    public Result<Map<String, Object>> removeFavorite(@RequestParam Long itemId,
                                                       HttpSession session) {
        try {
            User currentUser = (User) session.getAttribute("currentUser");
            if (currentUser == null) {
                return Result.error(401, "请先登录");
            }
            
            Map<String, Object> result = favoriteService.removeFavorite(currentUser.getId(), itemId);
            
            if ((Boolean) result.get("success")) {
                return Result.success(result);
            } else {
                return Result.error(400, (String) result.get("message"));
            }
            
        } catch (Exception e) {
            log.error("取消收藏失败", e);
            return Result.error("取消失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取收藏列表
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> getFavorites(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            HttpSession session) {
        try {
            User currentUser = (User) session.getAttribute("currentUser");
            if (currentUser == null) {
                return Result.error(401, "请先登录");
            }
            
            Map<String, Object> result = favoriteService.getFavorites(currentUser.getId(), page, size);
            
            if ((Boolean) result.get("success")) {
                return Result.success(result);
            } else {
                return Result.error(400, (String) result.get("message"));
            }
            
        } catch (Exception e) {
            log.error("获取收藏列表失败", e);
            return Result.error("获取失败：" + e.getMessage());
        }
    }
    
    /**
     * 检查是否已收藏
     */
    @GetMapping("/check")
    public Result<Boolean> checkFavorite(@RequestParam Long itemId,
                                          HttpSession session) {
        try {
            User currentUser = (User) session.getAttribute("currentUser");
            if (currentUser == null) {
                return Result.error(401, "请先登录");
            }
            
            boolean isFavorite = favoriteService.isFavorite(currentUser.getId(), itemId);
            return Result.success(isFavorite);
            
        } catch (Exception e) {
            log.error("检查收藏状态失败", e);
            return Result.error("检查失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取收藏数量
     */
    @GetMapping("/count")
    public Result<Long> getFavoriteCount(HttpSession session) {
        try {
            User currentUser = (User) session.getAttribute("currentUser");
            if (currentUser == null) {
                return Result.error(401, "请先登录");
            }
            
            long count = favoriteService.countFavorites(currentUser.getId());
            return Result.success(count);
            
        } catch (Exception e) {
            log.error("获取收藏数量失败", e);
            return Result.error("获取失败：" + e.getMessage());
        }
    }
}
