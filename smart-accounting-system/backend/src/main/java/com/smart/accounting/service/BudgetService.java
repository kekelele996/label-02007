package com.smart.accounting.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smart.accounting.aop.OperationLog;
import com.smart.accounting.common.ErrorCode;
import com.smart.accounting.dto.BudgetRequest;
import com.smart.accounting.entity.AccountRecord;
import com.smart.accounting.entity.Budget;
import com.smart.accounting.entity.Category;
import com.smart.accounting.exception.BusinessException;
import com.smart.accounting.mapper.AccountRecordMapper;
import com.smart.accounting.mapper.BudgetMapper;
import com.smart.accounting.mapper.CategoryMapper;
import com.smart.accounting.util.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BudgetService {

    private final BudgetMapper budgetMapper;
    private final CategoryMapper categoryMapper;
    private final AccountRecordMapper recordMapper;

    public List<Budget> getBudgetsByMonth(String budgetMonth) {
        Long userId = UserContext.getUserId();
        LambdaQueryWrapper<Budget> wrapper = new LambdaQueryWrapper<Budget>()
                .eq(Budget::getUserId, userId)
                .eq(Budget::getBudgetMonth, budgetMonth);

        List<Budget> budgets = budgetMapper.selectList(wrapper);

        if (budgets.isEmpty()) {
            return budgets;
        }

        Set<Long> categoryIds = budgets.stream()
                .map(Budget::getCategoryId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        if (!categoryIds.isEmpty()) {
            List<Category> categories = categoryMapper.selectList(
                    new LambdaQueryWrapper<Category>().in(Category::getId, categoryIds)
            );

            Map<Long, Category> categoryMap = categories.stream()
                    .collect(Collectors.toMap(Category::getId, c -> c));

            for (Budget budget : budgets) {
                if (budget.getCategoryId() != null) {
                    Category category = categoryMap.get(budget.getCategoryId());
                    if (category != null) {
                        budget.setCategoryName(category.getName());
                        budget.setCategoryIcon(category.getIcon());
                    }
                }
            }
        }

        YearMonth yearMonth = YearMonth.parse(budgetMonth, DateTimeFormatter.ofPattern("yyyy-MM"));
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        for (Budget budget : budgets) {
            BigDecimal spent = calculateSpentAmount(userId, startDate, endDate, budget.getCategoryId());
            budget.setSpentAmount(spent);
        }

        return budgets;
    }

    public Budget getBudgetById(Long id) {
        Long userId = UserContext.getUserId();
        Budget budget = budgetMapper.selectById(id);

        if (budget == null || !budget.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.BUDGET_NOT_FOUND);
        }

        return budget;
    }

    @OperationLog(module = "预算管理", operation = "新增预算")
    @Transactional(rollbackFor = Exception.class)
    public Budget createBudget(BudgetRequest request) {
        Long userId = UserContext.getUserId();

        LambdaQueryWrapper<Budget> wrapper = new LambdaQueryWrapper<Budget>()
                .eq(Budget::getUserId, userId)
                .eq(Budget::getBudgetMonth, request.getBudgetMonth())
                .eq(Budget::getCategoryId, request.getCategoryId());

        if (budgetMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ErrorCode.BUDGET_ALREADY_EXISTS);
        }

        Budget budget = new Budget();
        budget.setUserId(userId);
        budget.setBudgetMonth(request.getBudgetMonth());
        budget.setCategoryId(request.getCategoryId());
        budget.setAmount(request.getAmount());

        budgetMapper.insert(budget);
        log.info("创建预算: userId={}, budgetId={}, month={}, categoryId={}, amount={}",
                userId, budget.getId(), request.getBudgetMonth(), request.getCategoryId(), request.getAmount());
        return budget;
    }

    @OperationLog(module = "预算管理", operation = "修改预算")
    @Transactional(rollbackFor = Exception.class)
    public Budget updateBudget(Long id, BudgetRequest request) {
        Long userId = UserContext.getUserId();
        Budget budget = budgetMapper.selectById(id);

        if (budget == null || !budget.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.BUDGET_NOT_FOUND);
        }

        if (request.getCategoryId() != null ? !request.getCategoryId().equals(budget.getCategoryId()) : budget.getCategoryId() != null) {
            LambdaQueryWrapper<Budget> wrapper = new LambdaQueryWrapper<Budget>()
                    .eq(Budget::getUserId, userId)
                    .eq(Budget::getBudgetMonth, request.getBudgetMonth())
                    .eq(Budget::getCategoryId, request.getCategoryId())
                    .ne(Budget::getId, id);

            if (budgetMapper.selectCount(wrapper) > 0) {
                throw new BusinessException(ErrorCode.BUDGET_ALREADY_EXISTS);
            }
        }

        BigDecimal oldAmount = budget.getAmount();
        budget.setBudgetMonth(request.getBudgetMonth());
        budget.setCategoryId(request.getCategoryId());
        budget.setAmount(request.getAmount());

        budgetMapper.updateById(budget);
        log.info("更新预算: userId={}, budgetId={}, 原金额={}, 新金额={}",
                userId, id, oldAmount, request.getAmount());
        return budget;
    }

    @OperationLog(module = "预算管理", operation = "删除预算")
    @Transactional(rollbackFor = Exception.class)
    public void deleteBudget(Long id) {
        Long userId = UserContext.getUserId();
        Budget budget = budgetMapper.selectById(id);

        if (budget == null || !budget.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.BUDGET_NOT_FOUND);
        }

        budgetMapper.deleteById(id);
        log.info("删除预算: userId={}, budgetId={}, month={}", userId, id, budget.getBudgetMonth());
    }

    public Map<String, Object> getBudgetStatus(String budgetMonth) {
        Long userId = UserContext.getUserId();
        YearMonth yearMonth = YearMonth.parse(budgetMonth, DateTimeFormatter.ofPattern("yyyy-MM"));
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        LambdaQueryWrapper<Budget> wrapper = new LambdaQueryWrapper<Budget>()
                .eq(Budget::getUserId, userId)
                .eq(Budget::getBudgetMonth, budgetMonth);

        List<Budget> budgets = budgetMapper.selectList(wrapper);

        Budget totalBudget = budgets.stream()
                .filter(b -> b.getCategoryId() == null)
                .findFirst()
                .orElse(null);

        BigDecimal totalSpent = calculateSpentAmount(userId, startDate, endDate, null);

        Map<String, Object> result = new HashMap<>();
        result.put("totalBudget", totalBudget != null ? totalBudget.getAmount() : BigDecimal.ZERO);
        result.put("totalSpent", totalSpent);

        if (totalBudget != null && totalBudget.getAmount().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal percentage = totalSpent.multiply(new BigDecimal("100")).divide(totalBudget.getAmount(), 2, BigDecimal.ROUND_HALF_UP);
            result.put("percentage", percentage);
            result.put("status", calculateBudgetStatus(percentage));
        } else {
            result.put("percentage", BigDecimal.ZERO);
            result.put("status", "normal");
        }

        List<Budget> categoryBudgets = budgets.stream()
                .filter(b -> b.getCategoryId() != null)
                .collect(Collectors.toList());

        Set<Long> categoryIds = categoryBudgets.stream()
                .map(Budget::getCategoryId)
                .collect(Collectors.toSet());

        if (!categoryIds.isEmpty()) {
            List<Category> categories = categoryMapper.selectList(
                    new LambdaQueryWrapper<Category>().in(Category::getId, categoryIds)
            );
            Map<Long, Category> categoryMap = categories.stream()
                    .collect(Collectors.toMap(Category::getId, c -> c));

            for (Budget budget : categoryBudgets) {
                Category category = categoryMap.get(budget.getCategoryId());
                if (category != null) {
                    budget.setCategoryName(category.getName());
                    budget.setCategoryIcon(category.getIcon());
                }
                BigDecimal spent = calculateSpentAmount(userId, startDate, endDate, budget.getCategoryId());
                budget.setSpentAmount(spent);
            }
        }

        result.put("categoryBudgets", categoryBudgets);

        return result;
    }

    public Map<String, Object> checkBudgetBeforeCreate(Long categoryId, BigDecimal amount, String recordDateStr) {
        Long userId = UserContext.getUserId();
        LocalDate recordDate = LocalDate.parse(recordDateStr);
        String budgetMonth = recordDate.format(DateTimeFormatter.ofPattern("yyyy-MM"));

        YearMonth yearMonth = YearMonth.parse(budgetMonth, DateTimeFormatter.ofPattern("yyyy-MM"));
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        LambdaQueryWrapper<Budget> wrapper = new LambdaQueryWrapper<Budget>()
                .eq(Budget::getUserId, userId)
                .eq(Budget::getBudgetMonth, budgetMonth);

        List<Budget> budgets = budgetMapper.selectList(wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("showWarning", false);
        result.put("warnings", new ArrayList<>());

        Budget totalBudget = budgets.stream()
                .filter(b -> b.getCategoryId() == null)
                .findFirst()
                .orElse(null);

        if (totalBudget != null) {
            BigDecimal currentSpent = calculateSpentAmount(userId, startDate, endDate, null);
            BigDecimal newTotalSpent = currentSpent.add(amount);
            BigDecimal percentage = newTotalSpent.multiply(new BigDecimal("100")).divide(totalBudget.getAmount(), 2, BigDecimal.ROUND_HALF_UP);

            String status = calculateBudgetStatus(percentage);
            if (!"normal".equals(status)) {
                ((List<String>) result.get("warnings")).add(
                        String.format("总预算提醒：本月总预算 %.2f 元，添加此记录后将达到 %.2f 元（%.2f%%）",
                                totalBudget.getAmount(), newTotalSpent, percentage)
                );
                result.put("showWarning", true);
                result.put("totalBudgetStatus", status);
            }
        }

        Budget categoryBudget = budgets.stream()
                .filter(b -> b.getCategoryId() != null && b.getCategoryId().equals(categoryId))
                .findFirst()
                .orElse(null);

        if (categoryBudget != null) {
            BigDecimal currentSpent = calculateSpentAmount(userId, startDate, endDate, categoryId);
            BigDecimal newTotalSpent = currentSpent.add(amount);
            BigDecimal percentage = newTotalSpent.multiply(new BigDecimal("100")).divide(categoryBudget.getAmount(), 2, BigDecimal.ROUND_HALF_UP);

            String status = calculateBudgetStatus(percentage);
            if (!"normal".equals(status)) {
                ((List<String>) result.get("warnings")).add(
                        String.format("分类预算提醒：该分类预算 %.2f 元，添加此记录后将达到 %.2f 元（%.2f%%）",
                                categoryBudget.getAmount(), newTotalSpent, percentage)
                );
                result.put("showWarning", true);
                result.put("categoryBudgetStatus", status);
            }
        }

        return result;
    }

    private BigDecimal calculateSpentAmount(Long userId, LocalDate startDate, LocalDate endDate, Long categoryId) {
        LambdaQueryWrapper<AccountRecord> wrapper = new LambdaQueryWrapper<AccountRecord>()
                .eq(AccountRecord::getUserId, userId)
                .eq(AccountRecord::getType, 2)
                .ge(AccountRecord::getRecordDate, startDate)
                .le(AccountRecord::getRecordDate, endDate);

        if (categoryId != null) {
            wrapper.eq(AccountRecord::getCategoryId, categoryId);
        }

        List<AccountRecord> records = recordMapper.selectList(wrapper);
        return records.stream()
                .map(AccountRecord::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private String calculateBudgetStatus(BigDecimal percentage) {
        if (percentage.compareTo(new BigDecimal("100")) >= 0) {
            return "over";
        } else if (percentage.compareTo(new BigDecimal("80")) >= 0) {
            return "warning";
        } else {
            return "normal";
        }
    }
}
