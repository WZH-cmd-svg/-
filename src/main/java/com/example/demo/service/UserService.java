package com.example.demo.service;

import com.example.demo.dto.PageResult;
import com.example.demo.dto.Result;
import com.example.demo.dto.user.ChangePasswordDTO;
import com.example.demo.dto.user.LoginDTO;
import com.example.demo.dto.user.ProfileUpdateDTO;
import com.example.demo.dto.user.RegisterDTO;
import com.example.demo.dto.user.UserDTO;
import com.example.demo.entity.User;

import java.util.Optional;

/**
 * 用户服务接口
 */
public interface UserService {
    
    /**
     * 用户注册
     * @param dto 注册信息
     * @return 创建的用户
     */
    User register(RegisterDTO dto);
    
    /**
     * 用户登录
     * @param dto 登录信息
     * @return 登录成功的用户
     */
    User login(LoginDTO dto);
    
    /**
     * 根据 ID 查找用户
     * @param id 用户 ID
     * @return 用户信息
     */
    Optional<User> findById(Long id);
    
    /**
     * 根据学号查找用户
     * @param studentId 学号
     * @return 用户信息
     */
    Optional<User> findByStudentId(String studentId);
    
    /**
     * 获取用户信息
     * @param userId 用户 ID
     * @return 用户 DTO
     */
    UserDTO getUserProfile(Long userId);
    
    /**
     * 更新用户资料
     * @param userId 用户 ID
     * @param dto 更新信息
     * @return 更新后的用户
     */
    User updateProfile(Long userId, ProfileUpdateDTO dto);
    
    /**
     * 修改密码
     * @param userId 用户 ID
     * @param dto 密码信息
     */
    void changePassword(Long userId, ChangePasswordDTO dto);
    
    /**
     * 检查学号是否存在
     * @param studentId 学号
     * @return true-已存在/false-不存在
     */
    boolean existsByStudentId(String studentId);
    
    /**
     * 获取用户发布的物品列表
     * @param userId 用户 ID
     * @param page 页码
     * @param size 每页数量
     * @return 物品分页数据
     */
    PageResult<com.example.demo.entity.Item> getUserItems(Long userId, Integer page, Integer size);
}
