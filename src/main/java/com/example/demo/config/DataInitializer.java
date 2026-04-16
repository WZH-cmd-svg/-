package com.example.demo.config;

import com.example.demo.entity.Category;
import com.example.demo.entity.Tag;
import com.example.demo.entity.User;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.TagRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 数据初始化器 - 最后一个执行，确保 JPA 已创建表结构
 */
@Component
@Order(Ordered.LOWEST_PRECEDENCE)  // 最低优先级，最后执行
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private TagRepository tagRepository;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public void run(String... args) throws Exception {
        System.out.println("\n===========================================");
        System.out.println("开始初始化数据库...");
        System.out.println("===========================================\n");

        try {
            // 1. 创建默认管理员账号（仅当不存在时）
            User admin = userRepository.findByStudentId("admin").orElse(null);
            if (admin == null) {
                admin = new User();
                admin.setStudentId("admin");
                admin.setName("系统管理员");
                admin.setPassword("123456");
                admin.setPhone("13800138000");
                admin.setEmail("admin@school.com");
                admin.setDepartment("信息中心");
                admin.setRole(User.Role.ADMIN);
                admin.setStatus(1);
                admin.setCreditScore(100);
                userRepository.save(admin);
                System.out.println("✓ 创建管理员账号：admin/123456");
            } else {
                System.out.println("⚠ 管理员账号已存在，跳过...");
            }

            // 2. 创建基础物品类别
            if (categoryRepository.count() == 0) {
                String[][] categories = {
                    {"书籍资料", "📚"},
                    {"电子产品", "💻"},
                    {"生活用品", "🏠"},
                    {"服饰箱包", "🎒"},
                    {"证件卡片", "🪪"},
                    {"运动用品", "⚽"},
                    {"其他", "📦"}
                };
            
                for (int i = 0; i < categories.length; i++) {
                    Category category = new Category();
                    category.setName(categories[i][0]);
                    category.setIcon(categories[i][1]);
                    category.setParentId(0L);
                    category.setSortOrder(i + 1);
                    categoryRepository.save(category);
                }
                System.out.println("✓ 创建 " + categories.length + " 个物品类别");
            } else {
                System.out.println("⚠ 物品类别已存在，跳过...");
            }
            
            // 3. 创建热门标签
            if (tagRepository.count() == 0) {
                String[] tags = {
                    "手机", "钱包", "钥匙", "校园卡", "身份证",
                    "银行卡", "耳机", "水杯", "雨伞", "书包",
                    "笔记本电脑", "平板", "手表", "眼镜", "充电宝"
                };
            
                for (String tagName : tags) {
                    Tag tag = new Tag();
                    tag.setName(tagName);
                    tag.setIsHot(1);
                    tag.setUsageCount(0);
                    tagRepository.save(tag);
                }
                System.out.println("✓ 创建 " + tags.length + " 个热门标签");
            } else {
                System.out.println("⚠ 标签已存在，跳过...");
            }

            // 4. 创建测试用户（仅当不存在时）
            User user1 = userRepository.findByStudentId("2023001").orElse(null);
            if (user1 == null) {
                user1 = new User();
                user1.setStudentId("2023001");
                user1.setName("张三");
                user1.setPassword("admin123");
                user1.setPhone("13800138001");
                user1.setEmail("zhangsan@school.com");
                user1.setDepartment("计算机学院");
                user1.setRole(User.Role.USER);
                user1.setStatus(1);
                user1.setCreditScore(100);
                userRepository.save(user1);
            } else {
                System.out.println("⚠ 用户 2023001 已存在，跳过...");
            }
            
            User user2 = userRepository.findByStudentId("2023002").orElse(null);
            if (user2 == null) {
                user2 = new User();
                user2.setStudentId("2023002");
                user2.setName("李四");
                user2.setPassword("admin123");
                user2.setPhone("13800138002");
                user2.setEmail("lisi@school.com");
                user2.setDepartment("电子信息学院");
                user2.setRole(User.Role.USER);
                user2.setStatus(1);
                user2.setCreditScore(100);
                userRepository.save(user2);
                System.out.println("✓ 创建 2 个测试用户：2023001/admin123, 2023002/admin123");
            } else {
                System.out.println("⚠ 用户 2023002 已存在，跳过...");
            }
            
            System.out.println("✓ 所有初始化数据检查完成");

            System.out.println("数据库初始化完成！");
            System.out.println("===========================================");
            System.out.println("提示：如果账号已存在，密码为数据库中存储的值");
            System.out.println("===========================================");
        } catch (Exception e) {
            System.err.println("❌ 初始化数据失败：" + e.getMessage());
            e.printStackTrace();
            // 不抛出异常，让应用继续启动
        }
    }
}
