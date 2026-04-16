package com.example.demo.service;

import com.example.demo.entity.Category;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 物品类别服务类
 * 
 * @author Senior Full Stack Developer
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {
    
    private final CategoryRepository categoryRepository;
    private final ItemRepository itemRepository;
    
    /**
     * 获取所有一级类别（按排序）
     * 
     * @return 一级类别列表
     */
    public List<Category> getAllTopLevelCategories() {
        return categoryRepository.findByParentIdOrderBySortOrder(0L);
    }
    
    /**
     * 获取所有类别树形结构
     * 
     * @return 类别树形结构
     */
    public List<Category> getAllCategoriesTree() {
        return categoryRepository.findAllByOrderBySortOrderAsc();
    }
    
    /**
     * 根据父 ID 获取子类别
     * 
     * @param parentId 父类别 ID
     * @return 子类别列表
     */
    public List<Category> getChildCategories(Long parentId) {
        return categoryRepository.findByParentIdOrderBySortOrder(parentId);
    }
    
    /**
     * 添加类别
     * 
     * @param category 类别信息
     * @return 添加后的类别
     */
    @Transactional
    public Category addCategory(Category category) {
        // 如果未设置父 ID，默认为顶级类别
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        // 如果未设置排序，自动排在最后
        if (category.getSortOrder() == null || category.getSortOrder() == 0) {
            List<Category> allCategories = categoryRepository.findAll();
            int maxSort = allCategories.stream()
                    .mapToInt(c -> c.getSortOrder() != null ? c.getSortOrder() : 0)
                    .max()
                    .orElse(0);
            category.setSortOrder(maxSort + 1);
        }
        return categoryRepository.save(category);
    }
    
    /**
     * 更新类别
     * 
     * @param id 类别 ID
     * @param category 新的类别信息
     * @return 更新后的类别
     */
    @Transactional
    public Category updateCategory(Long id, Category category) {
        Category existingCategory = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("类别不存在"));
        
        existingCategory.setName(category.getName());
        existingCategory.setParentId(category.getParentId());
        existingCategory.setSortOrder(category.getSortOrder());
        existingCategory.setIcon(category.getIcon());
        
        return categoryRepository.save(existingCategory);
    }
    
    /**
     * 删除类别
     * 
     * @param id 类别 ID
     */
    @Transactional
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("类别不存在"));
        
        // 检查是否有子类别
        List<Category> childCategories = categoryRepository.findByParentIdOrderBySortOrder(id);
        if (!childCategories.isEmpty()) {
            throw new RuntimeException("该类别下还有子类别，无法删除");
        }
        
        // 检查是否有物品使用该类别
        long itemCount = itemRepository.countByCategoryId(id);
        if (itemCount > 0) {
            throw new RuntimeException("该类别下还有 " + itemCount + " 个物品，无法删除");
        }
        
        categoryRepository.delete(category);
    }
}
