package com.example.demo.constant;

/**
 * 系统常量类
 */
public class SystemConstants {
    
    /**
     * 用户相关常量
     */
    public static class User {
        /**
         * 用户状态：正常
         */
        public static final Integer STATUS_NORMAL = 1;
        
        /**
         * 用户状态：禁用
         */
        public static final Integer STATUS_DISABLED = 0;
        
        /**
         * 默认密码
         */
        public static final String DEFAULT_PASSWORD = "123456";
        
        /**
         * 默认头像
         */
        public static final String DEFAULT_AVATAR = "/images/default-avatar.png";
    }
    
    /**
     * 物品类型常量
     */
    public static class ItemType {
        /**
         * 失物
         */
        public static final String LOST = "LOST";
        
        /**
         * 招领
         */
        public static final String FOUND = "FOUND";
    }
    
    /**
     * 物品状态常量
     */
    public static class ItemStatus {
        /**
         * 待认领
         */
        public static final String PENDING = "PENDING";
        
        /**
         * 已认领
         */
        public static final String CLAIMED = "CLAIMED";
        
        /**
         * 已过期
         */
        public static final String EXPIRED = "EXPIRED";
    }
    
    /**
     * 认领状态常量
     */
    public static class ClaimStatus {
        /**
         * 待审核
         */
        public static final String PENDING = "PENDING";
        
        /**
         * 已通过
         */
        public static final String APPROVED = "APPROVED";
        
        /**
         * 已拒绝
         */
        public static final String REJECTED = "REJECTED";
        
        /**
         * 已完成
         */
        public static final String COMPLETED = "COMPLETED";
    }
    
    /**
     * 通知类型常量
     */
    public static class NotificationType {
        /**
         * 系统通知
         */
        public static final String SYSTEM = "SYSTEM";
        
        /**
         * 匹配通知
         */
        public static final String MATCH = "MATCH";
        
        /**
         * 认领通知
         */
        public static final String CLAIM = "CLAIM";
        
        /**
         * 评价通知
         */
        public static final String RATING = "RATING";
    }
    
    /**
     * 举报类型常量
     */
    public static class ReportType {
        /**
         * 虚假信息
         */
        public static final String FALSE_INFO = "FALSE_INFO";
        
        /**
         * 重复信息
         */
        public static final String DUPLICATE = "DUPLICATE";
        
        /**
         * 违规内容
         */
        public static final String VIOLATION = "VIOLATION";
        
        /**
         * 其他
         */
        public static final String OTHER = "OTHER";
    }
    
    /**
     * 举报状态常量
     */
    public static class ReportStatus {
        /**
         * 待处理
         */
        public static final String PENDING = "PENDING";
        
        /**
         * 处理中
         */
        public static final String PROCESSING = "PROCESSING";
        
        /**
         * 已解决
         */
        public static final String RESOLVED = "RESOLVED";
        
        /**
         * 已拒绝
         */
        public static final String REJECTED = "REJECTED";
    }
}
