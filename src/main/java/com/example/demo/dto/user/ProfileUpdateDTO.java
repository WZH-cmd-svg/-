package com.example.demo.dto.user;

import lombok.Data;

/**
 * 用户资料更新 DTO
 */
@Data
public class ProfileUpdateDTO {
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * 学院/部门
     */
    private String department;
    
    /**
     * 昵称
     */
    private String nickname;
    
    /**
     * 头像 URL
     */
    private String avatar;
}
