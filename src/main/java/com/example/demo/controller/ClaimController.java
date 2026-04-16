package com.example.demo.controller;

import com.example.demo.dto.PageResult;
import com.example.demo.dto.Result;
import com.example.demo.entity.Claim;
import com.example.demo.service.ClaimService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认领控制器
 */
@Slf4j
@RestController
@RequestMapping("/claim/api")
@RequiredArgsConstructor
public class ClaimController {
    
    private final ClaimService claimService;
    
    /**
     * 提交认领申请
     */
    @PostMapping("/submit")
    public Result<Claim> submitClaim(
            @RequestParam Long itemId,
            @RequestParam String reason,
            @RequestParam(required = false) String proofImages,
            @RequestParam(required = false) String contactPhone,
            javax.servlet.http.HttpSession session) {
        try {
            // 从 Session 获取当前登录用户
            com.example.demo.entity.User currentUser = (com.example.demo.entity.User) session.getAttribute("currentUser");
            if (currentUser == null) {
                return Result.error(401, "请先登录");
            }
            
            Claim claim = claimService.submitClaim(
                itemId, currentUser.getId(), reason, proofImages, contactPhone
            );
            
            return Result.success(claim);
            
        } catch (IllegalArgumentException e) {
            log.error("提交认领申请失败：{}", e.getMessage());
            return Result.error(400, e.getMessage());
        } catch (Exception e) {
            log.error("提交认领申请失败", e);
            return Result.error(500, "提交失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取我的认领记录
     */
    @GetMapping("/my-claims")
    public Result<PageResult<Map<String, Object>>> getMyClaims(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            javax.servlet.http.HttpSession session) {
        try {
            com.example.demo.entity.User currentUser = (com.example.demo.entity.User) session.getAttribute("currentUser");
            if (currentUser == null) {
                return Result.error(401, "请先登录");
            }
            
            PageResult<Map<String, Object>> result = claimService.getMyClaims(currentUser.getId(), page, size, status);
            return Result.success(result);
            
        } catch (Exception e) {
            log.error("获取我的认领记录失败", e);
            return Result.error(500, "获取失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取认领详情
     */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getClaimDetail(@PathVariable Long id) {
        try {
            Map<String, Object> detail = claimService.getClaimDetail(id);
            return Result.success(detail);
            
        } catch (Exception e) {
            log.error("获取认领详情失败", e);
            return Result.error(500, "获取失败：" + e.getMessage());
        }
    }
    
    /**
     * 审核通过认领申请
     */
    @PostMapping("/{id}/approve")
    public Result<Claim> approveClaim(@PathVariable Long id, javax.servlet.http.HttpSession session) {
        try {
            com.example.demo.entity.User currentUser = (com.example.demo.entity.User) session.getAttribute("currentUser");
            if (currentUser == null) {
                return Result.error(401, "请先登录");
            }
            
            Claim claim = claimService.approveClaim(id, currentUser.getId());
            return Result.success(claim);
            
        } catch (Exception e) {
            log.error("审核通过失败", e);
            return Result.error(500, "审核失败：" + e.getMessage());
        }
    }
    
    /**
     * 审核拒绝认领申请
     */
    @PostMapping("/{id}/reject")
    public Result<Claim> rejectClaim(
            @PathVariable Long id,
            @RequestParam(required = false) String reason,
            javax.servlet.http.HttpSession session) {
        try {
            com.example.demo.entity.User currentUser = (com.example.demo.entity.User) session.getAttribute("currentUser");
            if (currentUser == null) {
                return Result.error(401, "请先登录");
            }
            
            Claim claim = claimService.rejectClaim(id, currentUser.getId(), reason);
            return Result.success(claim);
            
        } catch (Exception e) {
            log.error("审核拒绝失败", e);
            return Result.error(500, "拒绝失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取发布者收到的认领申请列表
     */
    @GetMapping("/publisher/applications")
    public Result<PageResult<Map<String, Object>>> getPublisherApplications(
            @RequestParam Long publisherId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {
        try {
            PageResult<Map<String, Object>> result = claimService.getPublisherApplications(
                publisherId, page, size, status);
            return Result.success(result);
            
        } catch (Exception e) {
            log.error("获取认领申请列表失败", e);
            return Result.error(500, "获取失败：" + e.getMessage());
        }
    }
    
    /**
     * 撤销认领申请
     */
    @PostMapping("/{id}/cancel")
    public Result<Void> cancelClaim(@PathVariable Long id, javax.servlet.http.HttpSession session) {
        try {
            com.example.demo.entity.User currentUser = (com.example.demo.entity.User) session.getAttribute("currentUser");
            if (currentUser == null) {
                return Result.error(401, "请先登录");
            }
            
            claimService.cancelClaim(id, currentUser.getId());
            return Result.success(null);
            
        } catch (Exception e) {
            log.error("撤销认领申请失败", e);
            return Result.error(500, "撤销失败：" + e.getMessage());
        }
    }
    
    /**
     * 确认认领完成
     */
    @PostMapping("/{id}/complete")
    public Result<Claim> confirmComplete(@PathVariable Long id, javax.servlet.http.HttpSession session) {
        try {
            com.example.demo.entity.User currentUser = (com.example.demo.entity.User) session.getAttribute("currentUser");
            if (currentUser == null) {
                return Result.error(401, "请先登录");
            }
            
            Claim claim = claimService.confirmComplete(id, currentUser.getId());
            return Result.success(claim);
            
        } catch (Exception e) {
            log.error("确认认领完成失败", e);
            return Result.error(500, "确认失败：" + e.getMessage());
        }
    }
    
    /**
     * 提交评价
     */
    @PostMapping("/{id}/rating")
    public Result<Claim> submitRating(
            @PathVariable Long id,
            @RequestParam Integer rating,
            @RequestParam(required = false) String comment,
            javax.servlet.http.HttpSession session) {
        try {
            com.example.demo.entity.User currentUser = (com.example.demo.entity.User) session.getAttribute("currentUser");
            if (currentUser == null) {
                return Result.error(401, "请先登录");
            }
            
            Claim claim = claimService.submitRating(id, currentUser.getId(), rating, comment);
            return Result.success(claim);
            
        } catch (Exception e) {
            log.error("提交评价失败", e);
            return Result.error(500, "评价失败：" + e.getMessage());
        }
    }
}
