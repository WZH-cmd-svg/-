package com.example.demo.service;

import com.example.demo.dto.PageResult;
import com.example.demo.entity.*;
import com.example.demo.repository.ClaimRepository;
import com.example.demo.repository.ItemImageRepository;
import com.example.demo.repository.ItemRepository;
import com.example.demo.repository.NotificationRepository;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 认领服务接口
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ClaimService {
    
    private final ClaimRepository claimRepository;
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;
    private final ItemImageRepository itemImageRepository;
    
    /**
     * 提交认领申请
     */
    @Transactional(rollbackFor = Exception.class)
    public Claim submitClaim(Long itemId, Long claimantId, String reason, 
                             String proofImages, String contactPhone) {
        try {
            // 1. 验证物品是否存在
            Item item = itemRepository.findById(itemId)
                    .orElseThrow(() -> new RuntimeException("物品不存在"));
            
            // 2. 检查物品是否已被删除
            if (item.getIsDeleted() != null && item.getIsDeleted() == 1) {
                throw new RuntimeException("该物品已被删除，无法认领");
            }
            
            // 3. 检查物品状态，已完成/已认领的物品不能再被认领
            if ("CLAIMED".equals(item.getStatus()) || "COMPLETED".equals(item.getStatus()) || "DELETED".equals(item.getStatus())) {
                throw new RuntimeException("该物品已被认领或下架，无法再次认领");
            }
            
            // 4. 检查是否已提交过待审核的申请（已拒绝的记录不影响重新申请）
            boolean hasPendingClaim = claimRepository.existsByItemIdAndClaimantIdAndStatus(itemId, claimantId, "PENDING");
            if (hasPendingClaim) {
                throw new RuntimeException("您已提交过认领申请，请等待审核结果");
            }
            
            // 5. 只有招领（FOUND）才能被认领
            // LOST（失物）是失主发布的丢失信息，等待别人联系，不应该被认领
            // FOUND（招领）是捡到的人发布的信息，等待失主来认领
            if (!"FOUND".equals(item.getType())) {
                throw new RuntimeException("失物不需要认领，请联系发布者确认");
            }
            
            // 6. 不能认领自己发布的物品
            if (item.getPublisherId().equals(claimantId)) {
                throw new RuntimeException("不能认领自己发布的物品");
            }
            
            // 7. 创建认领记录
            Claim claim = new Claim();
            claim.setItemId(itemId);
            claim.setClaimantId(claimantId);
            claim.setPublisherId(item.getPublisherId());
            claim.setReason(reason);
            claim.setProofImages(proofImages);
            claim.setContactPhone(contactPhone);
            claim.setStatus("PENDING");
            
            Claim savedClaim = claimRepository.save(claim);
            log.info("✓ 认领申请提交成功，ID: {}", savedClaim.getId());
            
            // 8. 发送通知给发布者
            createNotification(savedClaim, item, claimantId, item.getPublisherId());
            
            return savedClaim;
            
        } catch (Exception e) {
            log.error("提交认领申请失败", e);
            throw new RuntimeException("提交失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 创建通知
     */
    private void createNotification(Claim claim, Item item, Long fromUserId, Long toUserId) {
        try {
            Notification notification = new Notification();
            notification.setUserId(toUserId);
            notification.setFromUserId(fromUserId);
            notification.setType("CLAIM_APPLICATION");
            notification.setTitle("新的认领申请");
            notification.setContent(String.format("用户 %s 申请认领您的物品：%s", 
                getUserNickname(fromUserId), item.getTitle()));
            notification.setRelatedId(claim.getId());
            notification.setIsRead(0);
            notification.setCreatedTime(LocalDateTime.now());
            
            notificationRepository.save(notification);
            log.info("✓ 通知已发送给发布者");
        } catch (Exception e) {
            log.error("创建通知失败", e);
            // 通知失败不影响主流程
        }
    }
    
    /**
     * 获取用户昵称
     */
    private String getUserNickname(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        return user != null ? user.getName() : "匿名用户";
    }
    
    /**
     * 获取我的认领记录
     */
    public PageResult<Map<String, Object>> getMyClaims(Long claimantId, int page, int size, String status) {
        try {
            Page<Claim> claimPage;
            
            if (status != null && !status.isEmpty() && !"all".equals(status)) {
                claimPage = claimRepository.findByClaimantIdAndStatusOrderByCreatedTimeDesc(
                    claimantId,
                    status,
                    PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdTime"))
                );
            } else {
                claimPage = claimRepository.findByClaimantIdOrderByCreatedTimeDesc(
                    claimantId,
                    PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdTime"))
                );
            }
            
            // 转换为包含物品信息的 Map
            List<Map<String, Object>> resultList = new ArrayList<>();
            for (Claim claim : claimPage.getContent()) {
                Map<String, Object> itemMap = convertClaimToMyClaimMap(claim);
                resultList.add(itemMap);
            }
            
            PageResult<Map<String, Object>> result = new PageResult<>(
                claimPage.getNumber() + 1,
                claimPage.getSize(),
                claimPage.getTotalElements(),
                resultList
            );
            
            log.info("获取我的认领记录成功，用户 ID: {}, 总数：{}", claimantId, result.getTotal());
            return result;
            
        } catch (Exception e) {
            log.error("获取我的认领记录失败", e);
            throw new RuntimeException("获取失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 审核认领申请 (通过)
     */
    @Transactional(rollbackFor = Exception.class)
    public Claim approveClaim(Long claimId, Long reviewerId) {
        try {
            Claim claim = claimRepository.findById(claimId)
                    .orElseThrow(() -> new RuntimeException("认领记录不存在"));
            
            // 更新认领状态
            claim.setStatus("APPROVED");
            claim.setReviewerId(reviewerId);
            claim.setReviewTime(LocalDateTime.now());
            
            // 更新物品状态
            Item item = itemRepository.findById(claim.getItemId())
                    .orElseThrow(() -> new RuntimeException("物品不存在"));
            item.setStatus("CLAIMED");
            itemRepository.save(item);
            
            Claim savedClaim = claimRepository.save(claim);
            log.info("✓ 认领申请已通过，物品 ID: {}", item.getId());
            
            // 发送通知给认领者
            createApproveNotification(claim, item, reviewerId);
            
            return savedClaim;
            
        } catch (Exception e) {
            log.error("审核认领申请失败", e);
            throw new RuntimeException("审核失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 审核认领申请 (拒绝)
     */
    @Transactional(rollbackFor = Exception.class)
    public Claim rejectClaim(Long claimId, Long reviewerId, String reason) {
        try {
            Claim claim = claimRepository.findById(claimId)
                    .orElseThrow(() -> new RuntimeException("认领记录不存在"));
            
            // 更新认领状态
            claim.setStatus("REJECTED");
            claim.setReviewerId(reviewerId);
            claim.setReviewTime(LocalDateTime.now());
            claim.setResponseMessage(reason);
            
            claim = claimRepository.save(claim);
            log.info("✓ 认领申请已拒绝，认领 ID: {}", claimId);
            
            // 发送通知给认领者
            createRejectNotification(claim, reason, reviewerId);
            
            return claim;
            
        } catch (Exception e) {
            log.error("拒绝认领申请失败", e);
            throw new RuntimeException("拒绝失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 创建通过通知
     */
    private void createApproveNotification(Claim claim, Item item, Long reviewerId) {
        try {
            Notification notification = new Notification();
            notification.setUserId(claim.getClaimantId());
            notification.setFromUserId(reviewerId);
            notification.setType("CLAIM_APPROVED");
            notification.setTitle("认领申请已通过");
            notification.setContent(String.format("恭喜！您的认领申请已通过，请联系对方取回物品：%s", 
                item.getTitle()));
            notification.setRelatedId(claim.getId());
            notification.setIsRead(0);
            notification.setCreatedTime(LocalDateTime.now());
            
            notificationRepository.save(notification);
            log.info("✓ 已通过通知已发送给认领者");
        } catch (Exception e) {
            log.error("创建通知失败", e);
        }
    }
    
    /**
     * 创建拒绝通知
     */
    private void createRejectNotification(Claim claim, String reason, Long reviewerId) {
        try {
            // 防止重复发送通知：检查是否已存在相同的通知
            List<Notification> existingNotifications = notificationRepository.findByUserIdAndRelatedIdAndType(
                claim.getClaimantId(), claim.getId(), "CLAIM_REJECTED"
            );
            
            if (existingNotifications != null && !existingNotifications.isEmpty()) {
                log.warn("⚠ 拒绝通知已存在，跳过重复发送，认领 ID: {}", claim.getId());
                return;
            }
            
            Notification notification = new Notification();
            notification.setUserId(claim.getClaimantId());
            notification.setFromUserId(reviewerId);
            notification.setType("CLAIM_REJECTED");
            notification.setTitle("认领申请被拒绝");
            notification.setContent(String.format("很遗憾，您的认领申请被拒绝。理由：%s", reason));
            notification.setRelatedId(claim.getId());
            notification.setIsRead(0);
            notification.setCreatedTime(LocalDateTime.now());
            
            notificationRepository.save(notification);
            log.info("✓ 已拒绝通知已发送给认领者 ID: {}", claim.getClaimantId());
        } catch (Exception e) {
            log.error("创建通知失败", e);
        }
    }
    
    /**
     * 获取发布者收到的认领申请列表
     */
    public PageResult<Map<String, Object>> getPublisherApplications(Long publisherId, int page, int size, String status) {
        try {
            Page<Claim> claimPage;
            
            if (status != null && !status.isEmpty() && !"all".equals(status)) {
                claimPage = claimRepository.findByPublisherIdAndStatusOrderByCreatedTimeDesc(
                    publisherId, 
                    status,
                    PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdTime"))
                );
            } else {
                claimPage = claimRepository.findByPublisherIdOrderByCreatedTimeDesc(
                    publisherId,
                    PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdTime"))
                );
            }
            
            // 转换为包含物品和认领者信息的 Map
            List<Map<String, Object>> resultList = new ArrayList<>();
            for (Claim claim : claimPage.getContent()) {
                Map<String, Object> itemMap = convertClaimToApplicationMap(claim);
                resultList.add(itemMap);
            }
            
            PageResult<Map<String, Object>> result = new PageResult<>(
                claimPage.getNumber() + 1,
                claimPage.getSize(),
                claimPage.getTotalElements(),
                resultList
            );
            
            log.info("获取发布者认领申请列表成功，发布者 ID: {}, 总数：{}", publisherId, result.getTotal());
            return result;
            
        } catch (Exception e) {
            log.error("获取发布者认领申请列表失败", e);
            throw new RuntimeException("获取失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 将 Claim 转换为 Application Map（包含关联信息）
     */
    private Map<String, Object> convertClaimToApplicationMap(Claim claim) {
        Map<String, Object> map = new HashMap<>();
        
        // 复制 Claim 的基本属性
        map.put("id", claim.getId());
        map.put("reason", claim.getReason());
        map.put("proofImages", claim.getProofImages());
        map.put("contactPhone", claim.getContactPhone());
        map.put("status", claim.getStatus());
        map.put("responseMessage", claim.getResponseMessage());
        map.put("createdTime", claim.getCreatedTime());
        
        // 获取物品信息和图片
        Item item = itemRepository.findById(claim.getItemId()).orElse(null);
        if (item != null) {
            map.put("itemId", item.getId());
            map.put("itemTitle", item.getTitle());
            map.put("itemLocation", item.getLocation());
            map.put("itemCreatedTime", item.getCreatedTime());
            
            // 获取物品图片
            List<ItemImage> images = itemImageRepository.findByItemIdOrderBySortOrder(item.getId());
            if (images != null && !images.isEmpty()) {
                map.put("itemImage", images.get(0).getImageUrl());
            } else {
                map.put("itemImage", null);
            }
        } else {
            map.put("itemImage", null);
        }
        
        // 获取认领者信息
        User claimant = userRepository.findById(claim.getClaimantId()).orElse(null);
        if (claimant != null) {
            map.put("claimantId", claimant.getId());
            map.put("claimantName", claimant.getName());
            map.put("claimantDepartment", claimant.getDepartment());
        }
        
        return map;
    }
    
    /**
     * 将 Claim 转换为我的认领 Map（包含关联信息）
     */
    private Map<String, Object> convertClaimToMyClaimMap(Claim claim) {
        Map<String, Object> map = new HashMap<>();
        
        // 复制 Claim 的基本属性
        map.put("id", claim.getId());
        map.put("itemId", claim.getItemId());
        map.put("reason", claim.getReason());
        map.put("proofImages", claim.getProofImages());
        map.put("contactPhone", claim.getContactPhone());
        map.put("status", claim.getStatus());
        map.put("responseMessage", claim.getResponseMessage());
        map.put("createdTime", claim.getCreatedTime());
        map.put("reviewTime", claim.getReviewTime());
        map.put("completeTime", claim.getCompleteTime());
        
        // 获取物品信息
        Item item = itemRepository.findById(claim.getItemId()).orElse(null);
        if (item != null) {
            map.put("itemTitle", item.getTitle());
            map.put("itemLocation", item.getLocation());
            map.put("itemType", item.getType());
            
            // 获取物品图片
            List<ItemImage> images = itemImageRepository.findByItemIdOrderBySortOrder(item.getId());
            if (images != null && !images.isEmpty()) {
                map.put("itemImage", images.get(0).getImageUrl());
            } else {
                map.put("itemImage", null);
            }
        }
        
        // 获取认领者信息
        User claimant = userRepository.findById(claim.getClaimantId()).orElse(null);
        if (claimant != null) {
            map.put("claimantId", claimant.getId());
            map.put("claimantName", claimant.getName());
        }
        
        // 获取发布者信息
        User publisher = userRepository.findById(claim.getPublisherId()).orElse(null);
        if (publisher != null) {
            map.put("publisherId", publisher.getId());
            map.put("publisherName", publisher.getName());
            map.put("publisherPhone", publisher.getPhone());
        }
        
        return map;
    }
    
    /**
     * 撤销认领申请
     */
    @Transactional(rollbackFor = Exception.class)
    public void cancelClaim(Long claimId, Long userId) {
        try {
            Claim claim = claimRepository.findById(claimId)
                    .orElseThrow(() -> new RuntimeException("认领记录不存在"));
            
            // 只有认领者本人可以撤销
            if (!claim.getClaimantId().equals(userId)) {
                throw new RuntimeException("无权撤销该认领申请");
            }
            
            // 只有待审核状态可以撤销
            if (!"PENDING".equals(claim.getStatus())) {
                throw new RuntimeException("只能撤销待审核的认领申请");
            }
            
            claimRepository.delete(claim);
            log.info("✓ 认领申请已撤销，ID: {}", claimId);
            
        } catch (Exception e) {
            log.error("撤销认领申请失败", e);
            throw new RuntimeException("撤销失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 确认认领完成
     */
    @Transactional(rollbackFor = Exception.class)
    public Claim confirmComplete(Long claimId, Long userId) {
        try {
            Claim claim = claimRepository.findById(claimId)
                    .orElseThrow(() -> new RuntimeException("认领记录不存在"));
            
            // 验证是否是双方中的一方
            if (!claim.getClaimantId().equals(userId) && !claim.getPublisherId().equals(userId)) {
                throw new RuntimeException("无权操作该认领记录");
            }
            
            // 只有通过状态才能确认完成
            if (!"APPROVED".equals(claim.getStatus())) {
                throw new RuntimeException("只有通过的认领申请才能确认完成");
            }
            
            // 检查是否已经有一方确认过
            boolean isClaimant = claim.getClaimantId().equals(userId);
            boolean alreadyConfirmed = isClaimant ? (claim.getRatingClaimant() != null) : 
                                                    (claim.getRatingPublisher() != null);
            
            if (alreadyConfirmed) {
                throw new RuntimeException("您已经确认过认领完成了");
            }
            
            // 更新状态为已完成（双方都确认后）
            claim.setStatus("COMPLETED");
            claim.setCompleteTime(LocalDateTime.now());
            
            // 标记当前用户已确认
            if (isClaimant) {
                claim.setRatingClaimant(5); // 默认好评
                // 增加认领者信用积分
                updateCreditScore(claim.getClaimantId(), 5, "完成认领");
            } else {
                claim.setRatingPublisher(5); // 默认好评
                // 增加发布者信用积分
                updateCreditScore(claim.getPublisherId(), 5, "完成认领");
            }
            
            Claim savedClaim = claimRepository.save(claim);
            log.info("✓ 认领已完成，ID: {}", claimId);
            
            // 发送通知给另一方
            if (isClaimant) {
                createCompleteNotification(claim, userId, claim.getPublisherId());
            } else {
                createCompleteNotification(claim, userId, claim.getClaimantId());
            }
            
            return savedClaim;
            
        } catch (Exception e) {
            log.error("确认认领完成失败", e);
            throw new RuntimeException("确认失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 创建完成通知
     */
    private void createCompleteNotification(Claim claim, Long fromUserId, Long toUserId) {
        try {
            Notification notification = new Notification();
            notification.setUserId(toUserId);
            notification.setFromUserId(fromUserId);
            notification.setType("CLAIM_COMPLETED");
            notification.setTitle("认领已完成");
            notification.setContent("对方已确认物品交接完成，感谢您的配合！");
            notification.setRelatedId(claim.getId());
            notification.setIsRead(0);
            notification.setCreatedTime(LocalDateTime.now());
            
            notificationRepository.save(notification);
            log.info("✓ 完成通知已发送");
        } catch (Exception e) {
            log.error("创建通知失败", e);
        }
    }
    
    /**
     * 提交评价
     */
    @Transactional(rollbackFor = Exception.class)
    public Claim submitRating(Long claimId, Long userId, Integer rating, String comment) {
        try {
            Claim claim = claimRepository.findById(claimId)
                    .orElseThrow(() -> new RuntimeException("认领记录不存在"));
            
            // 验证是否是双方中的一方
            if (!claim.getClaimantId().equals(userId) && !claim.getPublisherId().equals(userId)) {
                throw new RuntimeException("无权评价该认领记录");
            }
            
            // 只有完成状态才能评价
            if (!"COMPLETED".equals(claim.getStatus())) {
                throw new RuntimeException("只有已完成的认领才能评价");
            }
            
            // 验证评分范围
            if (rating < 1 || rating > 5) {
                throw new RuntimeException("评分必须在 1-5 星之间");
            }
            
            // 判断是认领者还是发布者
            boolean isClaimant = claim.getClaimantId().equals(userId);
            
            // 设置评价
            if (isClaimant) {
                claim.setRatingClaimant(rating);
                claim.setCommentClaimant(comment);
                // 根据评分增减信用积分
                int creditChange = (rating >= 4) ? 2 : -1;
                updateCreditScore(claim.getClaimantId(), creditChange, "认领评价");
            } else {
                claim.setRatingPublisher(rating);
                claim.setCommentPublisher(comment);
                // 根据评分增减信用积分
                int creditChange = (rating >= 4) ? 2 : -1;
                updateCreditScore(claim.getPublisherId(), creditChange, "认领评价");
            }
            
            Claim savedClaim = claimRepository.save(claim);
            log.info("✓ 评价已提交，认领 ID: {}, 评分：{}", claimId, rating);
            
            return savedClaim;
            
        } catch (Exception e) {
            log.error("提交评价失败", e);
            throw new RuntimeException("评价失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 更新用户信用积分
     */
    private void updateCreditScore(Long userId, int change, String reason) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            int newScore = user.getCreditScore() + change;
            // 信用积分上限 100，下限 0
            newScore = Math.min(100, Math.max(0, newScore));
            
            user.setCreditScore(newScore);
            userRepository.save(user);
            
            log.info("✓ 用户 {} 信用积分变更：{} -> {} (原因：{})", 
                userId, user.getCreditScore(), newScore, reason);
                
        } catch (Exception e) {
            log.error("更新信用积分失败", e);
            // 信用积分更新失败不影响主流程
        }
    }
    
    /**
     * 获取认领详情（包含更多信息）
     */
    public Map<String, Object> getClaimDetail(Long claimId) {
        try {
            Claim claim = claimRepository.findById(claimId)
                    .orElseThrow(() -> new RuntimeException("认领记录不存在"));
            
            Map<String, Object> result = new HashMap<>();
            result.put("claim", claim);
            
            // 获取物品信息
            Item item = itemRepository.findById(claim.getItemId()).orElse(null);
            result.put("item", item);
            
            // 获取认领者信息
            User claimant = userRepository.findById(claim.getClaimantId()).orElse(null);
            if (claimant != null) {
                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("id", claimant.getId());
                userInfo.put("name", claimant.getName());
                userInfo.put("phone", claimant.getPhone());
                userInfo.put("department", claimant.getDepartment());
                result.put("claimant", userInfo);
            }
            
            // 获取发布者信息
            User publisher = userRepository.findById(claim.getPublisherId()).orElse(null);
            if (publisher != null) {
                Map<String, Object> publisherInfo = new HashMap<>();
                publisherInfo.put("id", publisher.getId());
                publisherInfo.put("name", publisher.getName());
                publisherInfo.put("phone", publisher.getPhone());
                publisherInfo.put("department", publisher.getDepartment());
                result.put("publisher", publisherInfo);
            }
            
            return result;
            
        } catch (Exception e) {
            log.error("获取认领详情失败", e);
            throw new RuntimeException("获取失败：" + e.getMessage(), e);
        }
    }
}