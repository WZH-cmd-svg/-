package com.example.demo.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * 数据库表结构初始化器 - 已禁用，使用 JPA ddl-auto=create 自动建表
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SchemaInitializer implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        // 已禁用，让 JPA 自动建表
        System.out.println("\n===========================================");
        System.out.println("使用 JPA 自动建表模式 (ddl-auto=create)...");
        System.out.println("===========================================\n");
        
        // if (false) {
        //     // 读取 SQL 文件并执行
        //     ClassPathResource resource = new ClassPathResource("sql/init.sql");
        //     Scanner scanner = new Scanner(resource.getInputStream(), StandardCharsets.UTF_8.name());
        //     scanner.useDelimiter(";");

        //     int statementCount = 0;
        //     while (scanner.hasNext()) {
        //         String statement = scanner.next().trim();
        //         if (!statement.isEmpty() && !statement.startsWith("--")) {
        //             try {
        //                 jdbcTemplate.execute(statement);
        //                 statementCount++;
        //             } catch (Exception e) {
        //                 // 忽略已存在的错误
        //                 if (!e.getMessage().contains("already exists") && !e.getMessage().contains("Duplicate")) {
        //                     System.out.println("⚠ 执行 SQL 失败：" + e.getMessage());
        //                 }
        //             }
        //         }
        //     }
        //     scanner.close();

        //     System.out.println("✓ 成功执行 " + statementCount + " 条 SQL 语句");
        // } catch (Exception e) {
        //     System.err.println("❌ 初始化表结构失败：" + e.getMessage());
        //     e.printStackTrace();
        //     // 不抛出异常，让应用继续启动
        // }
        
        // System.out.println("\n===========================================");
    }
}
