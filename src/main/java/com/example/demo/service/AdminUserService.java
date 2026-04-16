package com.example.demo.service;

import com.example.demo.dto.PageResult;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 管理员用户服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminUserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    /**
     * 获取用户列表
     */
    public PageResult<User> getUserList(int page, int size, String keyword, String status, String role) {
        try {
            PageRequest pageRequest = PageRequest.of(
                page - 1, 
                size, 
                Sort.by(Sort.Direction.DESC, "createdTime")
            );
            
            Page<User> userPage;
            
            if (keyword != null && !keyword.isEmpty()) {
                // 按关键词搜索（姓名、学号、手机号）
                userPage = userRepository.findByKeyword("%" + keyword + "%", pageRequest);
            } else if (role != null && !role.isEmpty()) {
                // 按角色筛选
                userPage = userRepository.findByRole(User.Role.valueOf(role), pageRequest);
            } else if (status != null && !status.isEmpty() && !"all".equals(status)) {
                // 按状态筛选
                int statusCode = Integer.parseInt(status);
                userPage = userRepository.findByStatus(statusCode, pageRequest);
            } else {
                // 获取全部
                userPage = userRepository.findAll(pageRequest);
            }
            
            PageResult<User> result = new PageResult<>(
                userPage.getNumber() + 1,
                userPage.getSize(),
                userPage.getTotalElements(),
                userPage.getContent()
            );
            
            log.info("获取用户列表成功，总数：{}", result.getTotal());
            return result;
            
        } catch (Exception e) {
            log.error("获取用户列表失败", e);
            throw new RuntimeException("获取失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 获取用户详情
     */
    public User getUserDetail(Long userId) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            log.info("获取用户详情成功，ID: {}", userId);
            return user;
            
        } catch (Exception e) {
            log.error("获取用户详情失败", e);
            throw new RuntimeException("获取失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 启用/禁用用户
     */
    @Transactional(rollbackFor = Exception.class)
    public User toggleUserStatus(Long userId) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            // 不能禁用管理员自己
            if (user.getRole() == User.Role.ADMIN) {
                throw new RuntimeException("不能禁用管理员账号");
            }
            
            // 切换状态
            user.setStatus(user.getStatus() == 1 ? 0 : 1);
            User savedUser = userRepository.save(user);
            
            log.info("✓ 用户状态已切换，ID: {}, 新状态：{}", userId, user.getStatus());
            return savedUser;
            
        } catch (Exception e) {
            log.error("切换用户状态失败", e);
            throw new RuntimeException("操作失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 重置用户密码
     */
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(Long userId) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            // 重置为默认密码 123456
            String defaultPassword = "123456";
            user.setPassword(passwordEncoder.encode(defaultPassword));
            userRepository.save(user);
            
            log.info("✓ 用户密码已重置，ID: {}", userId);
            
        } catch (Exception e) {
            log.error("重置用户密码失败", e);
            throw new RuntimeException("重置失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 删除用户
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long userId) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            // 不能删除管理员
            if (user.getRole() == User.Role.ADMIN) {
                throw new RuntimeException("不能删除管理员账号");
            }
            
            userRepository.delete(user);
            log.info("✓ 用户已删除，ID: {}", userId);
            
        } catch (Exception e) {
            log.error("删除用户失败", e);
            throw new RuntimeException("删除失败：" + e.getMessage(), e);
        }
    }
}
