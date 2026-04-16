package com.example.demo.interceptor;

import com.example.demo.entity.User;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录拦截器 - 检查用户是否已登录
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {
    
    /**
     * 在请求处理之前进行拦截
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 获取 Session
        HttpSession session = request.getSession();
        
        // 从 Session 中获取用户信息
        User user = (User) session.getAttribute("currentUser");
        
        // 调试日志
        System.out.println("=== LoginInterceptor ===");
        System.out.println("请求 URL: " + request.getRequestURI());
        System.out.println("Session ID: " + session.getId());
        System.out.println("currentUser: " + (user != null ? user.getName() : "null"));
        
        // 如果用户未登录
        if (user == null) {
            System.out.println("用户未登录，重定向到登录页");
            // 如果是 AJAX 请求，返回 JSON
            if ("XMLHttpRequest".equals(request.getHeader("X-Requested-With"))) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"message\":\"请先登录\"}");
                return false;
            }
            
            // 普通请求，重定向到登录页
            String redirectURL = request.getContextPath() + "/login";
            response.sendRedirect(redirectURL);
            return false;
        }
        
        System.out.println("用户已登录，放行");
        // 用户已登录，放行
        return true;
    }
}
