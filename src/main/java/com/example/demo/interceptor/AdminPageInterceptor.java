package com.example.demo.interceptor;

import com.example.demo.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * 权限验证拦截器 - 处理页面访问的权限验证
 */
@Slf4j
@Component
public class AdminPageInterceptor implements HandlerInterceptor {
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        log.info("=== AdminPageInterceptor 被调用 ===");
        log.info("请求路径：{}", request.getRequestURI());
        
        // 获取 Session
        HttpSession session = request.getSession();
        
        // 从 Session 中获取用户信息
        User user = (User) session.getAttribute("currentUser");
        
        if (user == null) {
            log.warn("用户未登录，重定向到登录页");
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        
        log.info("当前用户：{}, 角色：{}, 状态：{}", user.getStudentId(), user.getRole(), user.getStatus());
        
        // 检查用户状态
        if (user.getStatus() != 1) {
            log.warn("用户状态异常，重定向到登录页");
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        
        // 检查是否是管理员
        if (user.getRole() != User.Role.ADMIN) {
            log.error("普通用户尝试访问管理员页面：{}", user.getStudentId());
            // 普通用户访问管理员页面，显示 403
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "您没有权限访问此页面");
            return false;
        }
        
        log.info("✓ 权限验证通过，放行");
        // 权限验证通过，放行
        return true;
    }
}
