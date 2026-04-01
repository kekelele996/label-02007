package com.smart.accounting.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smart.accounting.entity.AccountRecord;
import com.smart.accounting.entity.Category;
import com.smart.accounting.entity.User;
import com.smart.accounting.mapper.AccountRecordMapper;
import com.smart.accounting.mapper.CategoryMapper;
import com.smart.accounting.mapper.UserMapper;
import com.smart.accounting.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 数据初始化器 - 创建测试用户和示例数据
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final CategoryService categoryService;
    private final CategoryMapper categoryMapper;
    private final AccountRecordMapper accountRecordMapper;
    
    @Override
    public void run(String... args) {
        initTestUsers();
    }
    
    private void initTestUsers() {
        // 检查test用户是否存在
        User test = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, "test"));
        
        boolean isNewUser = (test == null);
        
        if (isNewUser) {
            test = new User();
            test.setUsername("test");
            test.setPassword(passwordEncoder.encode("123456"));
            test.setNickname("测试用户");
            userMapper.insert(test);
            categoryService.initDefaultCategories(test.getId());
            log.info("初始化测试用户: test");
        } else {
            test.setPassword(passwordEncoder.encode("123456"));
            userMapper.updateById(test);
            log.info("更新测试用户密码: test");
        }
        
        // 初始化示例记账数据
        initSampleRecords(test.getId(), isNewUser);
    }
    
    private void initSampleRecords(Long userId, boolean isNewUser) {
        // 检查是否已有记录
        Long count = accountRecordMapper.selectCount(new LambdaQueryWrapper<AccountRecord>()
                .eq(AccountRecord::getUserId, userId));
        
        if (count > 0) {
            log.info("用户已有记账数据，跳过示例数据初始化");
            return;
        }
        
        // 获取用户的分类
        List<Category> categories = categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .eq(Category::getUserId, userId));
        
        if (categories.isEmpty()) {
            log.warn("用户没有分类数据，跳过示例数据初始化");
            return;
        }
        
        // 按类型分组分类
        Category salaryCategory = findCategoryByName(categories, "工资");
        Category bonusCategory = findCategoryByName(categories, "奖金");
        Category foodCategory = findCategoryByName(categories, "餐饮");
        Category transportCategory = findCategoryByName(categories, "交通");
        Category shoppingCategory = findCategoryByName(categories, "购物");
        Category entertainmentCategory = findCategoryByName(categories, "娱乐");
        Category medicalCategory = findCategoryByName(categories, "医疗");
        Category housingCategory = findCategoryByName(categories, "住房");
        
        LocalDate today = LocalDate.now();
        
        // 本月数据
        if (salaryCategory != null) {
            createRecord(userId, salaryCategory.getId(), 1, new BigDecimal("15000"), today.withDayOfMonth(5), "本月工资");
        }
        if (foodCategory != null) {
            createRecord(userId, foodCategory.getId(), 2, new BigDecimal("35.50"), today.minusDays(1), "午餐");
            createRecord(userId, foodCategory.getId(), 2, new BigDecimal("68"), today.minusDays(2), "晚餐聚会");
            createRecord(userId, foodCategory.getId(), 2, new BigDecimal("25"), today.minusDays(3), "早餐+咖啡");
        }
        if (transportCategory != null) {
            createRecord(userId, transportCategory.getId(), 2, new BigDecimal("200"), today.withDayOfMonth(1), "月度地铁卡充值");
            createRecord(userId, transportCategory.getId(), 2, new BigDecimal("45"), today.minusDays(5), "打车");
        }
        if (shoppingCategory != null) {
            createRecord(userId, shoppingCategory.getId(), 2, new BigDecimal("299"), today.minusDays(7), "买衣服");
            createRecord(userId, shoppingCategory.getId(), 2, new BigDecimal("158"), today.minusDays(10), "日用品");
        }
        if (entertainmentCategory != null) {
            createRecord(userId, entertainmentCategory.getId(), 2, new BigDecimal("88"), today.minusDays(4), "电影票");
        }
        
        // 上月数据
        LocalDate lastMonth = today.minusMonths(1);
        if (salaryCategory != null) {
            createRecord(userId, salaryCategory.getId(), 1, new BigDecimal("15000"), lastMonth.withDayOfMonth(5), "上月工资");
        }
        if (bonusCategory != null) {
            createRecord(userId, bonusCategory.getId(), 1, new BigDecimal("3000"), lastMonth.withDayOfMonth(15), "项目奖金");
        }
        if (foodCategory != null) {
            createRecord(userId, foodCategory.getId(), 2, new BigDecimal("1200"), lastMonth.withDayOfMonth(28), "本月餐饮汇总");
        }
        if (housingCategory != null) {
            createRecord(userId, housingCategory.getId(), 2, new BigDecimal("3500"), lastMonth.withDayOfMonth(1), "房租");
        }
        if (medicalCategory != null) {
            createRecord(userId, medicalCategory.getId(), 2, new BigDecimal("256"), lastMonth.withDayOfMonth(20), "看病买药");
        }
        
        // 两个月前数据
        LocalDate twoMonthsAgo = today.minusMonths(2);
        if (salaryCategory != null) {
            createRecord(userId, salaryCategory.getId(), 1, new BigDecimal("15000"), twoMonthsAgo.withDayOfMonth(5), "工资");
        }
        if (foodCategory != null) {
            createRecord(userId, foodCategory.getId(), 2, new BigDecimal("980"), twoMonthsAgo.withDayOfMonth(28), "餐饮");
        }
        if (housingCategory != null) {
            createRecord(userId, housingCategory.getId(), 2, new BigDecimal("3500"), twoMonthsAgo.withDayOfMonth(1), "房租");
        }
        if (shoppingCategory != null) {
            createRecord(userId, shoppingCategory.getId(), 2, new BigDecimal("520"), twoMonthsAgo.withDayOfMonth(18), "网购");
        }
        
        log.info("初始化示例记账数据完成，用户ID: {}", userId);
    }
    
    private Category findCategoryByName(List<Category> categories, String name) {
        return categories.stream()
                .filter(c -> c.getName().equals(name))
                .findFirst()
                .orElse(null);
    }
    
    private void createRecord(Long userId, Long categoryId, Integer type, BigDecimal amount, LocalDate date, String remark) {
        AccountRecord record = new AccountRecord();
        record.setUserId(userId);
        record.setCategoryId(categoryId);
        record.setType(type);
        record.setAmount(amount);
        record.setRecordDate(date);
        record.setRemark(remark);
        accountRecordMapper.insert(record);
    }
}
