package com.example.demo.config;

import com.example.demo.entity.Item;
import com.example.demo.entity.ItemImage;
import com.example.demo.entity.Tag;
import com.example.demo.entity.User;
import com.example.demo.repository.ItemImageRepository;
import com.example.demo.repository.ItemRepository;
import com.example.demo.repository.TagRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * 物品测试数据初始化器
 */
@Component
@Order(Ordered.LOWEST_PRECEDENCE - 1)  // 在 DataInitializer 之前执行
public class ItemTestDataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private ItemImageRepository itemImageRepository;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("\n===========================================");
        System.out.println("开始创建物品测试数据...");
        System.out.println("===========================================\n");

        try {
            // 检查是否已有物品数据
            if (itemRepository.count() > 0) {
                System.out.println("⚠ 物品数据已存在，跳过创建...");
                System.out.println("===========================================");
                return;
            }

            // 获取测试用户
            User user1 = userRepository.findByStudentId("2023001").orElse(null);
            User user2 = userRepository.findByStudentId("2023002").orElse(null);

            if (user1 == null || user2 == null) {
                System.out.println("⚠ 测试用户不存在，等待 DataInitializer 创建...");
                Thread.sleep(2000); // 等待 2 秒
                user1 = userRepository.findByStudentId("2023001").orElse(null);
                user2 = userRepository.findByStudentId("2023002").orElse(null);
            }

            // 如果还是没有用户，就退出
            if (user1 == null) {
                System.out.println("❌ 无法获取测试用户，跳过物品创建");
                return;
            }

            // 创建测试物品数据
            createTestItems(user1, user2);

            System.out.println("✓ 物品测试数据创建完成！");
            System.out.println("===========================================");

        } catch (Exception e) {
            System.err.println("❌ 创建物品测试数据失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void createTestItems(User user1, User user2) throws Exception {
        // 测试物品数据
        Object[][][] itemsData = {
            // 失物 - 电子产品
            {
                {"手机", "iPhone 14 Pro，银色，256G", "LOST", "图书馆", "1", "1"},
                {"笔记本电脑", "ThinkPad X1 Carbon，黑色", "LOST", "教学楼 A 座", "1", "2"},
                {"iPad", "iPad Pro 11 寸，深空灰", "LOST", "食堂", "1", "3"},
                {"AirPods", "AirPods Pro 二代", "LOST", "操场", "1", "4"},
            },
            // 失物 - 生活用品
            {
                {"水杯", "保温杯，白色", "LOST", "图书馆", "1", "5"},
                {"雨伞", "黑色折叠伞", "LOST", "教学楼 B 座", "1", "6"},
                {"钱包", "棕色皮质钱包", "LOST", "操场", "1", "7"},
            },
            // 失物 - 书籍资料
            {
                {"高等数学教材", "第七版，同济大学", "LOST", "图书馆", "1", "8"},
                {"英语词典", "牛津高阶英汉双解词典", "LOST", "教学楼 A 座", "1", "9"},
            },
            // 失物 - 服饰箱包
            {
                {"书包", "Nike 双肩包，黑色", "LOST", "食堂", "1", "10"},
                {"外套", "优衣库羽绒服，蓝色", "LOST", "操场", "1", "11"},
            },
            // 招领 - 电子产品
            {
                {"手机", "华为 Mate 50，黑色", "FOUND", "图书馆", "1", "12"},
                {"充电宝", "小米充电宝，10000mAh", "FOUND", "教学楼 A 座", "1", "13"},
                {"耳机", "Sony 头戴式耳机", "FOUND", "食堂", "1", "14"},
            },
            // 招领 - 生活用品
            {
                {"钥匙", "一串钥匙，有红色挂件", "FOUND", "操场", "1", "15"},
                {"水杯", "运动水杯，蓝色", "FOUND", "图书馆", "1", "16"},
                {"眼镜", "近视眼镜，黑色框", "FOUND", "教学楼 B 座", "1", "17"},
            },
            // 招领 - 证件卡片
            {
                {"校园卡", "张三的校园卡", "FOUND", "食堂", "1", "18"},
                {"身份证", "李四的身份证", "FOUND", "图书馆", "1", "19"},
            },
            // 招领 - 其他
            {
                {"书包", "灰色双肩包", "FOUND", "操场", "1", "20"},
            }
        };

        int itemCount = 0;
        for (Object[][] categoryItems : itemsData) {
            for (Object[] itemData : categoryItems) {
                String title = (String) itemData[0];
                String description = (String) itemData[1];
                String type = (String) itemData[2];
                String location = (String) itemData[3];
                String categoryId = (String) itemData[4];
                String tagId = (String) itemData[5];

                Item item = new Item();
                item.setTitle(title);
                item.setDescription(description);
                item.setType(type);
                item.setLocation(location);
                item.setCategoryId(Long.valueOf(categoryId));
                item.setStatus("PENDING"); // 待认领
                item.setIsUrgent((int) (Math.random() > 0.7 ? 1 : 0)); // 30% 概率为紧急
                item.setViewCount((int) (Math.random() * 100)); // 随机浏览量
                item.setPublisherId(user1.getId());
                item.setCreatedTime(LocalDateTime.now().minusDays((int) (Math.random() * 30)));
                item.setUpdatedTime(LocalDateTime.now());

                // 设置联系人信息
                item.setContactName(user1.getName());
                item.setContactPhone(user1.getPhone());

                Item savedItem = itemRepository.save(item);
                itemCount++;

                // 为物品添加图片（使用占位图）
                ItemImage image = new ItemImage();
                image.setItemId(savedItem.getId());
                image.setImageUrl("https://via.placeholder.com/400x300/667eea/ffffff?text=" + title);
                image.setSortOrder(0);
                itemImageRepository.save(image);

                // 为物品添加标签
                Tag tag = tagRepository.findById(Long.valueOf(tagId)).orElse(null);
                if (tag != null) {
                    // 这里可以添加 ItemTag 关联，但为了简化，暂时跳过
                }
            }
        }

        System.out.println("✓ 创建了 " + itemCount + " 个测试物品");
    }
}
