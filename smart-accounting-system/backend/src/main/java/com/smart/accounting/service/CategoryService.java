package com.smart.accounting.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smart.accounting.aop.OperationLog;
import com.smart.accounting.common.ErrorCode;
import com.smart.accounting.dto.CategoryRequest;
import com.smart.accounting.entity.AccountRecord;
import com.smart.accounting.entity.Category;
import com.smart.accounting.exception.BusinessException;
import com.smart.accounting.mapper.AccountRecordMapper;
import com.smart.accounting.mapper.CategoryMapper;
import com.smart.accounting.util.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryService {
    
    private final CategoryMapper categoryMapper;
    private final AccountRecordMapper recordMapper;
    
    public List<Category> getCategories(Integer type) {
        Long userId = UserContext.getUserId();
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<Category>()
                .eq(Category::getUserId, userId)
                .orderByAsc(Category::getSortOrder);
        
        if (type != null) {
            wrapper.eq(Category::getType, type);
        }
        return categoryMapper.selectList(wrapper);
    }
    
    @OperationLog(module = "分类管理", operation = "新增分类")
    public Category createCategory(CategoryRequest request) {
        Long userId = UserContext.getUserId();
        
        Category category = new Category();
        category.setUserId(userId);
        category.setName(request.getName());
        category.setIcon(request.getIcon());
        category.setType(request.getType());
        category.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        
        categoryMapper.insert(category);
        log.info("创建分类: userId={}, categoryId={}, name={}, type={}", 
                userId, category.getId(), request.getName(), request.getType() == 1 ? "收入" : "支出");
        return category;
    }
    
    @OperationLog(module = "分类管理", operation = "修改分类")
    public Category updateCategory(Long id, CategoryRequest request) {
        Long userId = UserContext.getUserId();
        Category category = categoryMapper.selectById(id);
        
        if (category == null || !category.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.CATEGORY_NOT_FOUND);
        }
        
        String oldName = category.getName();
        category.setName(request.getName());
        category.setIcon(request.getIcon());
        category.setType(request.getType());
        if (request.getSortOrder() != null) {
            category.setSortOrder(request.getSortOrder());
        }
        
        categoryMapper.updateById(category);
        log.info("更新分类: userId={}, categoryId={}, 原名称={}, 新名称={}", 
                userId, id, oldName, request.getName());
        return category;
    }
    
    @OperationLog(module = "分类管理", operation = "删除分类")
    public void deleteCategory(Long id) {
        Long userId = UserContext.getUserId();
        Category category = categoryMapper.selectById(id);
        
        if (category == null || !category.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.CATEGORY_NOT_FOUND);
        }
        
        // 检查分类下是否有记录
        Long recordCount = recordMapper.selectCount(new LambdaQueryWrapper<AccountRecord>()
                .eq(AccountRecord::getCategoryId, id)
                .eq(AccountRecord::getUserId, userId));
        
        if (recordCount > 0) {
            throw new BusinessException(ErrorCode.CATEGORY_IN_USE);
        }
        
        categoryMapper.deleteById(id);
        log.info("删除分类: userId={}, categoryId={}, name={}", userId, id, category.getName());
    }
    
    public void initDefaultCategories(Long userId) {
        // 收入分类 (使用 Element Plus 图标)
        String[][] incomeCategories = {
            {"工资", "Wallet"},
            {"奖金", "Trophy"},
            {"投资收益", "TrendCharts"},
            {"兼职", "Suitcase"},
            {"其他收入", "Plus"}
        };
        
        // 支出分类 (使用 Element Plus 图标)
        String[][] expenseCategories = {
            {"餐饮", "Bowl"},
            {"交通", "Van"},
            {"购物", "ShoppingCart"},
            {"娱乐", "Film"},
            {"住房", "House"},
            {"医疗", "FirstAidKit"},
            {"教育", "Reading"},
            {"其他支出", "MoreFilled"}
        };
        
        int order = 1;
        for (String[] cat : incomeCategories) {
            Category category = new Category();
            category.setUserId(userId);
            category.setName(cat[0]);
            category.setIcon(cat[1]);
            category.setType(1);
            category.setSortOrder(order++);
            categoryMapper.insert(category);
        }
        
        order = 1;
        for (String[] cat : expenseCategories) {
            Category category = new Category();
            category.setUserId(userId);
            category.setName(cat[0]);
            category.setIcon(cat[1]);
            category.setType(2);
            category.setSortOrder(order++);
            categoryMapper.insert(category);
        }
        
        log.info("初始化默认分类: userId={}", userId);
    }
}
