package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 用户页面控制器
 */
@Controller
public class PageController {
    
    /**
     * 登录页面
     */
    @GetMapping("/login")
    public String login() {
        return "login";
    }
    
    /**
     * 注册页面
     */
    @GetMapping("/register")
    public String register() {
        return "register";
    }
    
    /**
     * 权限测试页面
     */
    @GetMapping("/test-permission")
    public String testPermission() {
        return "test-permission";
    }
    
    /**
     * 发布物品页面
     */
    @GetMapping("/publish")
    public String publish() {
        return "publish";
    }
    
    /**
     * 物品列表页面
     */
    @GetMapping("/item/list")
    public String itemList() {
        return "item-list";
    }
    
    /**
     * 物品详情页
     */
    @GetMapping("/item/{id}")
    public String itemDetail() {
        return "item-detail";
    }
    
    /**
     * 搜索页面
     */
    @GetMapping("/search")
    public String search() {
        return "search";
    }
    
    /**
     * 我的发布页面
     */
    @GetMapping("/my-items")
    public String myItems() {
        return "my-items";
    }
    
    /**
     * 我的认领页面
     */
    @GetMapping("/my-claims")
    public String myClaims() {
        return "my-claims";
    }
    
    /**
     * 消息中心页面
     */
    @GetMapping("/messages")
    public String messages() {
        return "messages";
    }
    
    /**
     * 认领申请管理页面（发布者查看认领申请）
     */
    @GetMapping("/claim-applications")
    public String claimApplications(javax.servlet.http.HttpSession session) {
        // 检查用户是否登录
        com.example.demo.entity.User user = (com.example.demo.entity.User) session.getAttribute("currentUser");
        if (user == null) {
            return "redirect:/login";
        }
        return "claim-applications";
    }
    
    /**
     * 认领物品页面
     */
    @GetMapping("/claim/{id}")
    public String claim() {
        return "claim";
    }
}
