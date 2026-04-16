package com.example.demo.aspect;

import com.example.demo.annotation.RequireRole;
import com.example.demo.entity.User;
import com.example.demo.exception.BusinessException;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * 权限控制切面 - 基于 @RequireRole 注解进行权限校验
 * 
 * @author Senior Full Stack Developer
 * @version 1.0
 */
@Aspect
@Component
public class PermissionAspect {
    
    /**
     * 前置通知 - 在标注了 @RequireRole 注解的方法执行前进行权限校验
     * 
     * @param joinPoint 连接点
     * @throws BusinessException 权限不足时抛出异常
     */
    @Before("@annotation(com.example.demo.annotation.RequireRole)")
    public void checkPermission(JoinPoint joinPoint) throws BusinessException {
        // 获取方法签名
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        
        // 获取 @RequireRole 注解
        RequireRole requireRole = method.getAnnotation(RequireRole.class);
        if (requireRole == null) {
            return;
        }
        
        // 获取需要的角色列表
        User.Role[] requiredRoles = requireRole.value();
        String message = requireRole.message();
        
        // 获取当前请求
        ServletRequestAttributes attributes = 
            (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new BusinessException("无法获取请求上下文");
        }
        
        HttpServletRequest request = attributes.getRequest();
        HttpSession session = request.getSession();
        
        // 从 Session 中获取用户信息
        User currentUser = (User) session.getAttribute("currentUser");
        
        // 检查用户是否登录
        if (currentUser == null) {
            throw new BusinessException(401, "请先登录");
        }
        
        // 检查用户状态
        if (currentUser.getStatus() != 1) {
            throw new BusinessException("您的账号已被禁用，请联系管理员");
        }
        
        // 检查用户角色权限
        User.Role userRole = currentUser.getRole();
        boolean hasPermission = Arrays.asList(requiredRoles).contains(userRole);
        
        if (!hasPermission) {
            // 构造详细的错误信息
            String roleNames = Arrays.stream(requiredRoles)
                .map(Enum::name)
                .reduce((a, b) -> a + "或" + b)
                .orElse("管理员");
            
            throw new BusinessException(
                403,
                String.format("权限不足！您需要是 [%s] 角色才能执行此操作。当前角色：%s", 
                    roleNames, userRole.name())
            );
        }
        
        // 权限校验通过
        System.out.println("✓ 权限验证通过 - 用户：" + currentUser.getName() + 
                          ", 角色：" + currentUser.getRole() + 
                          ", 方法：" + method.getName());
    }
}
