package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security 配置类
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * BCrypt 密码编码器
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 安全过滤链配置
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 禁用 CSRF（我们使用 Session，不需要 CSRF）
            .csrf().disable()
            .authorizeHttpRequests((authz) -> authz
                // 允许静态资源和公开页面、API 匿名访问
                .antMatchers("/", "/index", "/index.html", "/login", "/register", "/profile", "/dashboard", "/publish", "/search", "/my-items", "/my-claims", "/claim-applications", "/messages", "/my/**", "/claim/**", "/favicon.ico", "/user/api/**", "/item/**", "/item/upload", "/item/upload/**", "/item/api/**", "/items", "/category/api/**", "/tag/api/**", "/notification/api/**", "/admin/**", "/uploads/**", "/css/**", "/js/**", "/images/**", "/webjars/**", "/components/**", "/favorite/api/**", "/favorites", "/report/api/**").permitAll()
                // 其他所有请求需要认证
                .anyRequest().authenticated()
            )
            // 禁用 Spring Security 默认的表单登录，使用我们自己的登录接口
            .formLogin().disable()
            // 禁用 HTTP Basic 认证
            .httpBasic().disable()
            // 配置 CORS
            .cors()
            .and()
            .headers().frameOptions().disable() // 允许 iframe
            .and()
            .logout((logout) -> logout
                .logoutSuccessUrl("/")
                .permitAll()
            );
        
        return http.build();
    }
}
