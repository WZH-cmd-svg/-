package com.example.demo.config;

import com.example.demo.interceptor.AdminPageInterceptor;
import com.example.demo.interceptor.LoginInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置
 */
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {
    
    private final LoginInterceptor loginInterceptor;
    private final AdminPageInterceptor adminPageInterceptor;
    
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册登录拦截器
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/dashboard/**", "/profile/**", "/publish/**", "/my/**", "/claim/**", "/admin/**")
                .excludePathPatterns("/login", "/register", "/index", "/", "/favicon.ico", "/css/**", "/js/**", "/images/**", "/webjars/**", "/components/**")
                // 排除所有 API 接口，让 Controller 自己处理认证
                .excludePathPatterns("/user/api/**", "/item/api/**", "/category/api/**", "/tag/api/**", "/index/api/**", "/claim/api/**");
        
        // 注册管理员页面拦截器（专门处理/admin 路径的权限验证）
        registry.addInterceptor(adminPageInterceptor)
                .addPathPatterns("/admin/**");
    }
}
