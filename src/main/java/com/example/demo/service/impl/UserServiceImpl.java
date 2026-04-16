package com.example.demo.service.impl;

import com.example.demo.dto.PageResult;
import com.example.demo.dto.user.LoginDTO;
import com.example.demo.dto.user.RegisterDTO;
import com.example.demo.dto.user.UserDTO;
import com.example.demo.entity.Item;
import com.example.demo.entity.User;
import com.example.demo.exception.BusinessException;
import com.example.demo.repository.ItemRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public User register(RegisterDTO dto) {
        log.info("用户注册，学号：{}", dto.getStudentId());
        
        // 1. 验证两次密码是否一致
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new BusinessException("两次输入的密码不一致");
        }
        
        // 2. 检查学号是否已存在
        if (userRepository.existsByStudentId(dto.getStudentId())) {
            throw new BusinessException("该学号已被注册，请更换学号或尝试登录");
        }
        
        // 3. 检查手机号是否已存在（如果提供了手机号）
        if (dto.getPhone() != null && !dto.getPhone().isEmpty()) {
            Optional<User> existingUser = userRepository.findByPhone(dto.getPhone());
            if (existingUser.isPresent()) {
                throw new BusinessException("该手机号已被绑定，请更换手机号");
            }
        }
        
        // 4. 检查邮箱是否已存在（如果提供了邮箱）
        if (dto.getEmail() != null && !dto.getEmail().isEmpty()) {
            Optional<User> existingUser = userRepository.findByEmail(dto.getEmail());
            if (existingUser.isPresent()) {
                throw new BusinessException("该邮箱已被绑定，请更换邮箱");
            }
        }
        
        // 3. 创建用户对象
        User user = new User();
        user.setStudentId(dto.getStudentId());
        user.setName(dto.getName());
        
        // 4. 密码明文存储
        user.setPassword(dto.getPassword());
        
        // 5. 设置手机号、邮箱、学院/部门
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setDepartment(dto.getDepartment());
        
        // 6. 设置默认值
        user.setRole(User.Role.USER);
        user.setStatus(1);
        user.setCreditScore(100);
        
        // 6. 保存用户到数据库
        User savedUser = userRepository.save(user);
        log.info("用户注册成功，ID: {}, 学号：{}", savedUser.getId(), savedUser.getStudentId());
        
        return savedUser;
    }
    
    @Override
    public boolean existsByStudentId(String studentId) {
        return userRepository.existsByStudentId(studentId);
    }
    
    // 其他方法将在后续天数实现
    @Override
    public User login(LoginDTO dto) {
        log.info("用户登录，学号：{}", dto.getStudentId());
        
        // 1. 根据学号查找用户
        Optional<User> userOpt = userRepository.findByStudentId(dto.getStudentId());
        
        // 2. 账号不存在
        if (!userOpt.isPresent()) {
            throw new BusinessException("账号不存在，请先注册");
        }
        
        User user = userOpt.get();
        
        // 3. 检查账号是否被禁用（status 为 0 或 null 都表示禁用）
        if (user.getStatus() == null || user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用，请联系管理员");
        }
        
        // 4. 验证密码（明文比较）
        if (!dto.getPassword().equals(user.getPassword())) {
            throw new BusinessException("密码错误，请重新输入");
        }
        
        log.info("用户登录成功，ID: {}, 学号：{}", user.getId(), user.getStudentId());
        
        return user;
    }
    
    @Override
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
    
    @Override
    public Optional<User> findByStudentId(String studentId) {
        return userRepository.findByStudentId(studentId);
    }
    
    @Override
    public com.example.demo.dto.user.UserDTO getUserProfile(Long userId) {
        log.info("获取用户资料，用户 ID: {}", userId);
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException("用户不存在"));
        
        com.example.demo.dto.user.UserDTO dto = new com.example.demo.dto.user.UserDTO();
        dto.setId(user.getId());
        dto.setStudentId(user.getStudentId());
        dto.setName(user.getName());
        dto.setPhone(user.getPhone());
        dto.setEmail(user.getEmail());
        dto.setDepartment(user.getDepartment());
        dto.setNickname(user.getNickname());
        dto.setRole(user.getRole().name());
        dto.setStatus(user.getStatus());
        dto.setAvatar(user.getAvatar());
        dto.setCreditScore(user.getCreditScore());
        
        return dto;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public User updateProfile(Long userId, com.example.demo.dto.user.ProfileUpdateDTO dto) {
        log.info("更新用户资料，用户 ID: {}", userId);
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException("用户不存在"));
        
        // 检查手机号是否已被其他用户使用
        if (dto.getPhone() != null && !dto.getPhone().isEmpty()) {
            Optional<User> existingUser = userRepository.findByPhone(dto.getPhone());
            if (existingUser.isPresent() && !existingUser.get().getId().equals(userId)) {
                throw new BusinessException("该手机号已被其他账号绑定");
            }
            user.setPhone(dto.getPhone());
        }
        
        // 检查邮箱是否已被其他用户使用
        if (dto.getEmail() != null && !dto.getEmail().isEmpty()) {
            Optional<User> existingUser = userRepository.findByEmail(dto.getEmail());
            if (existingUser.isPresent() && !existingUser.get().getId().equals(userId)) {
                throw new BusinessException("该邮箱已被其他账号绑定");
            }
            user.setEmail(dto.getEmail());
        }
        
        user.setDepartment(dto.getDepartment());
        
        // 更新昵称
        if (dto.getNickname() != null) {
            user.setNickname(dto.getNickname());
        }
        
        if (dto.getAvatar() != null) {
            user.setAvatar(dto.getAvatar());
        }
        
        User updatedUser = userRepository.save(user);
        log.info("用户资料更新成功，ID: {}", userId);
        
        return updatedUser;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Long userId, com.example.demo.dto.user.ChangePasswordDTO dto) {
        log.info("修改用户密码，用户 ID: {}", userId);
        
        // 验证两次新密码是否一致
        if (!dto.getNewPassword().equals(dto.getConfirmNewPassword())) {
            throw new BusinessException("两次输入的新密码不一致");
        }
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException("用户不存在"));
        
        // 验证原密码（明文比较，因为数据库中密码是明文存储）
        if (!dto.getOldPassword().equals(user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        
        // 直接保存明文密码
        user.setPassword(dto.getNewPassword());
        userRepository.save(user);
        
        log.info("用户密码修改成功，ID: {}", userId);
    }
    
    @Override
    public PageResult<com.example.demo.entity.Item> getUserItems(Long userId, Integer page, Integer size) {
        log.info("获取用户发布的物品，用户 ID: {}, 页码：{}, 每页数量：{}", userId, page, size);
        
        try {
            // 创建分页对象
            Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdTime"));
            
            // 查询用户发布的物品
            Page<Item> itemPage = itemRepository.findByPublisherIdOrderByCreatedTimeDesc(userId, pageable);
            
            // 转换为 PageResult
            PageResult<Item> result = new PageResult<>(
                itemPage.getNumber() + 1,
                itemPage.getSize(),
                itemPage.getTotalElements(),
                itemPage.getContent()
            );
            
            log.info("获取用户发布的物品成功，用户 ID: {}, 总数：{}", userId, result.getTotal());
            return result;
            
        } catch (Exception e) {
            log.error("获取用户发布的物品失败", e);
            throw new RuntimeException("获取失败：" + e.getMessage(), e);
        }
    }
}
