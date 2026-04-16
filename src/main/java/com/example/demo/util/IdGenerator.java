package com.example.demo.util;

import org.springframework.util.StringUtils;

import java.util.UUID;

/**
 * ID 生成器工具类
 */
public class IdGenerator {
    
    /**
     * 生成 UUID（不带横线）
     * @return UUID 字符串
     */
    public static String generateUUID() {
        return UUID.randomUUID().toString().replace("-", "");
    }
    
    /**
     * 生成短 UUID（8 位）
     * @return 短 UUID 字符串
     */
    public static String generateShortUUID() {
        return generateUUID().substring(0, 8);
    }
}
