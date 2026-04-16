package com.example.demo.controller;

import com.example.demo.annotation.RequireRole;
import com.example.demo.dto.Result;
import com.example.demo.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;

/**
 * 管理员专用控制器 - 用于测试权限控制
 * 
 * @author Senior Full Stack Developer
 * @version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/admin/api")
@RequiredArgsConstructor
public class AdminTestController {
    
    /**
     * 管理员专属接口示例
     * 只有 ADMIN 角色可以访问
     */
    @GetMapping("/test-admin-only")
    @RequireRole(User.Role.ADMIN)
    @ResponseBody
    public Result<Map<String, Object>> testAdminOnly(HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        
        Map<String, Object> data = new HashMap<>();
        data.put("message", "✓ 您已成功访问管理员专属接口！");
        data.put("currentUser", currentUser.getName() + " (" + currentUser.getRole() + ")");
        data.put("timestamp", System.currentTimeMillis());
        
        log.info("管理员接口被调用：{}", currentUser.getStudentId());
        return Result.success(data);
    }
    
    /**
     * 普通用户和管理员都可以访问的接口示例
     */
    @GetMapping("/test-user-or-admin")
    @RequireRole({User.Role.USER, User.Role.ADMIN})
    @ResponseBody
    public Result<Map<String, Object>> testUserOrAdmin(HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        
        Map<String, Object> data = new HashMap<>();
        data.put("message", "✓ 您已成功访问普通接口！");
        data.put("currentUser", currentUser.getName() + " (" + currentUser.getRole() + ")");
        data.put("timestamp", System.currentTimeMillis());
        
        log.info("普通接口被调用：{}", currentUser.getStudentId());
        return Result.success(data);
    }
}
