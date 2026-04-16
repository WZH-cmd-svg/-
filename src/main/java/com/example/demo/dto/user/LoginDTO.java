package com.example.demo.dto.user;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 用户登录请求 DTO
 */
@Data
public class LoginDTO {
    
    /**
     * 学号/工号
     */
    @NotBlank(message = "学号不能为空")
    private String studentId;
    
    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    private String password;
    
    /**
     * 是否记住我
     */
    private boolean rememberMe = false;
}
