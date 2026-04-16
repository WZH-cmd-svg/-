package com.example.demo;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GeneratePassword {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        // 生成 admin123 的 BCrypt 哈希
        String hashedPassword = encoder.encode("admin123");
        
        System.out.println("原始密码：admin123");
        System.out.println("BCrypt 哈希：" + hashedPassword);
        System.out.println();
        
        // 验证
        boolean matches = encoder.matches("admin123", hashedPassword);
        System.out.println("验证结果：" + matches);
    }
}
