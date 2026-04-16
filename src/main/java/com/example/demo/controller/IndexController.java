package com.example.demo.controller;

import com.example.demo.entity.User;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;

import javax.servlet.http.HttpSession;

/**
 * 首页控制器
 */
@Controller
public class IndexController {
    
    /**
     * 首页
     * @return 首页视图
     */
    @GetMapping({"/", "/index.html"})
    public String index(Model model, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser != null) {
            model.addAttribute("isLoggedIn", true);
            model.addAttribute("currentUser", currentUser);
        } else {
            model.addAttribute("isLoggedIn", false);
        }
        return "index";
    }
}
