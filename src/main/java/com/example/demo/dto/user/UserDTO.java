package com.example.demo.dto.user;

import lombok.Data;

/**
 * 用户信息响应 DTO
 */
@Data
public class UserDTO {
    
    /**
     * 用户 ID
     */
    private Long id;
    
    /**
     * 学号/工号
     */
    private String studentId;
    
    /**
     * 姓名
     */
    private String name;
    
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
     * 角色：USER/ADMIN
     */
    private String role;
    
    /**
     * 状态：0 禁用/1 正常
     */
    private Integer status;
    
    /**
     * 头像 URL
     */
    private String avatar;
    
    /**
     * 信用积分
     */
    private Integer creditScore;
}
