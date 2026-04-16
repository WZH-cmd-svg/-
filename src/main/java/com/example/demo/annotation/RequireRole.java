package com.example.demo.annotation;

import com.example.demo.entity.User;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 权限注解 - 用于标注需要特定角色权限才能访问的方法
 * 
 * @author Senior Full Stack Developer
 * @version 1.0
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireRole {
    
    /**
     * 需要的角色数组
     * 可以指定多个角色，用户拥有其中任意一个角色即可访问
     * 
     * @return 角色数组
     */
    User.Role[] value();
    
    /**
     * 错误提示信息
     * 
     * @return 错误提示消息
     */
    String message() default "您没有权限执行此操作";
}
