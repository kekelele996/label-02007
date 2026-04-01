package com.smart.accounting.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smart.accounting.aop.OperationLog;
import com.smart.accounting.common.ErrorCode;
import com.smart.accounting.dto.BudgetRequest;
import com.smart.accounting.entity.AccountRecord;
import com.smart.accounting.entity.Budget;
import com.smart.accounting.exception.BusinessException;
import com.smart.accounting.mapper.AccountRecordMapper;
import com.smart.accounting.mapper.BudgetMapper;
import com.smart.accounting.util.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BudgetService {
    
    private final BudgetMapper budgetMapper;
    private final AccountRecordMapper recordMapper;
    
    public List<Budget> getBudgets(String budgetMonth) {
        Long userId = UserContext.getUserId();
        LambdaQueryWrapper<Budget> wrapper = new LambdaQueryWrapper<Budget>()
                .eq(Budget::getUserId, userId)
                .orderByDesc(Budget::getBudgetMonth)
                .orderByAsc(Budget::getCategoryId);
        
        if (budgetMonth != null && !budgetMonth.isEmpty()) {
            wrapper.eq(Budget::getBudgetMonth, budgetMonth);
        }
        
        return budgetMapper.selectList(wrapper);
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
    public Budget createBudget(BudgetRequest request) {
        Long userId = UserContext.getUserId();
        
        LambdaQueryWrapper<Budget> wrapper = new LambdaQueryWrapper<Budget>()
                .eq(Budget::getUserId, userId)
                .eq(Budget::getBudgetMonth, request.getBudgetMonth())
                .eq(Budget::getCategoryId, request.getCategoryId());
        
        Budget existing = budgetMapper.selectOne(wrapper);
        if (existing != null) {
            throw new BusinessException(ErrorCode.BUDGET_ALREADY_EXISTS);
        }
        
        Budget budget = new Budget();
        budget.setUserId(userId);
        budget.setCategoryId(request.getCategoryId());
        budget.setAmount(request.getAmount());
        budget.setBudgetMonth(request.getBudgetMonth());
        
        budgetMapper.insert(budget);
        log.info("创建预算: userId={}, budgetMonth={}, categoryId={}, amount={}",
                userId, request.getBudgetMonth(), request.getCategoryId(), request.getAmount());
        return budget;
    }
    
    @OperationLog(module = "预算管理", operation = "修改预算")
    public Budget updateBudget(Long id, BudgetRequest request) {
        Long userId = UserContext.getUserId();
        Budget budget = budgetMapper.selectById(id);
        
        if (budget == null || !budget.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.BUDGET_NOT_FOUND);
        }
        
        if (!budget.getBudgetMonth().equals(request.getBudgetMonth()) ||
                !Objects.equals(budget.getCategoryId(), request.getCategoryId())) {
            LambdaQueryWrapper<Budget> wrapper = new LambdaQueryWrapper<Budget>()
                    .eq(Budget::getUserId, userId)
                    .eq(Budget::getBudgetMonth, request.getBudgetMonth())
                    .eq(Budget::getCategoryId, request.getCategoryId())
                    .ne(Budget::getId, id);
            
            Budget existing = budgetMapper.selectOne(wrapper);
            if (existing != null) {
                throw new BusinessException(ErrorCode.BUDGET_ALREADY_EXISTS);
            }
        }
        
        budget.setCategoryId(request.getCategoryId());
        budget.setAmount(request.getAmount());
        budget.setBudgetMonth(request.getBudgetMonth());
        
        budgetMapper.updateById(budget);
        log.info("更新预算: userId={}, budgetId={}", userId, id);
        return budget;
    }
    
    @OperationLog(module = "预算管理", operation = "删除预算")
    public void deleteBudget(Long id) {
        Long userId = UserContext.getUserId();
        Budget budget = budgetMapper.selectById(id);
        
        if (budget == null || !budget.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.BUDGET_NOT_FOUND);
        }
        
        budgetMapper.deleteById(id);
        log.info("删除预算: userId={}, budgetId={}", userId, id);
    }
    
    public Map<String, Object> getBudgetProgress(String budgetMonth) {
        Long userId = UserContext.getUserId();
        
        LambdaQueryWrapper<Budget> budgetWrapper = new LambdaQueryWrapper<Budget>()
                .eq(Budget::getUserId, userId)
                .eq(Budget::getBudgetMonth, budgetMonth);
        List<Budget> budgets = budgetMapper.selectList(budgetWrapper);
        
        Budget totalBudget = budgets.stream()
                .filter(b -> b.getCategoryId() == null)
                .findFirst()
                .orElse(null);
        
        List<Budget> categoryBudgets = budgets.stream()
                .filter(b -> b.getCategoryId() != null)
                .collect(Collectors.toList());
        
        LocalDate startDate = LocalDate.parse(budgetMonth + "-01");
        LocalDate endDate = startDate.plusMonths(1).minusDays(1);
        
        LambdaQueryWrapper<AccountRecord> recordWrapper = new LambdaQueryWrapper<AccountRecord>()
                .eq(AccountRecord::getUserId, userId)
                .eq(AccountRecord::getType, 2)
                .between(AccountRecord::getRecordDate, startDate, endDate);
        
        List<AccountRecord> expenses = recordMapper.selectList(recordWrapper);
        
        BigDecimal totalExpense = expenses.stream()
                .map(AccountRecord::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        Map<String, Object> result = new HashMap<>();
        result.put("budgetMonth", budgetMonth);
        
        if (totalBudget != null) {
            BigDecimal budgetAmount = totalBudget.getAmount();
            int percentage = budgetAmount.compareTo(BigDecimal.ZERO) > 0
                    ? totalExpense.multiply(BigDecimal.valueOf(100)).divide(budgetAmount, 0, RoundingMode.HALF_UP).intValue()
                    : 0;
            
            Map<String, Object> totalProgress = new HashMap<>();
            totalProgress.put("budgetId", totalBudget.getId());
            totalProgress.put("budgetAmount", totalBudget.getAmount());
            totalProgress.put("actualAmount", totalExpense);
            totalProgress.put("remainingAmount", totalBudget.getAmount().subtract(totalExpense));
            totalProgress.put("percentage", Math.min(percentage, 100));
            totalProgress.put("status", getBudgetStatus(percentage));
            result.put("totalBudget", totalProgress);
        } else {
            result.put("totalBudget", null);
        }
        
        List<Map<String, Object>> categoryProgressList = new ArrayList<>();
        for (Budget catBudget : categoryBudgets) {
            BigDecimal catExpense = expenses.stream()
                    .filter(e -> catBudget.getCategoryId().equals(e.getCategoryId()))
                    .map(AccountRecord::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            int percentage = catBudget.getAmount().compareTo(BigDecimal.ZERO) > 0
                    ? catExpense.multiply(BigDecimal.valueOf(100)).divide(catBudget.getAmount(), 0, RoundingMode.HALF_UP).intValue()
                    : 0;
            
            Map<String, Object> catProgress = new HashMap<>();
            catProgress.put("budgetId", catBudget.getId());
            catProgress.put("categoryId", catBudget.getCategoryId());
            catProgress.put("budgetAmount", catBudget.getAmount());
            catProgress.put("actualAmount", catExpense);
            catProgress.put("remainingAmount", catBudget.getAmount().subtract(catExpense));
            catProgress.put("percentage", Math.min(percentage, 100));
            catProgress.put("status", getBudgetStatus(percentage));
            categoryProgressList.add(catProgress);
        }
        result.put("categoryBudgets", categoryProgressList);
        
        return result;
    }
    
    public Map<String, Object> checkBudgetWarning(String recordDate, Long categoryId, BigDecimal amount) {
        Long userId = UserContext.getUserId();
        String budgetMonth = recordDate.substring(0, 7);
        
        LambdaQueryWrapper<Budget> budgetWrapper = new LambdaQueryWrapper<Budget>()
                .eq(Budget::getUserId, userId)
                .eq(Budget::getBudgetMonth, budgetMonth)
                .isNull(Budget::getCategoryId);
        Budget totalBudget = budgetMapper.selectOne(budgetWrapper);
        
        Map<String, Object> result = new HashMap<>();
        result.put("hasWarning", false);
        result.put("warnings", new ArrayList<>());
        
        if (totalBudget == null) {
            return result;
        }
        
        LocalDate startDate = LocalDate.parse(budgetMonth + "-01");
        LocalDate endDate = startDate.plusMonths(1).minusDays(1);
        
        LambdaQueryWrapper<AccountRecord> recordWrapper = new LambdaQueryWrapper<AccountRecord>()
                .eq(AccountRecord::getUserId, userId)
                .eq(AccountRecord::getType, 2)
                .between(AccountRecord::getRecordDate, startDate, endDate);
        
        List<AccountRecord> expenses = recordMapper.selectList(recordWrapper);
        BigDecimal totalExpense = expenses.stream()
                .map(AccountRecord::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .add(amount);
        
        int percentage = totalBudget.getAmount().compareTo(BigDecimal.ZERO) > 0
                ? totalExpense.multiply(BigDecimal.valueOf(100)).divide(totalBudget.getAmount(), 0, RoundingMode.HALF_UP).intValue()
                : 0;
        
        List<Map<String, String>> warnings = new ArrayList<>();
        
        if (percentage >= 100) {
            Map<String, String> warning = new HashMap<>();
            warning.put("level", "danger");
            warning.put("message", String.format("本月总支出已达到预算的%d%%，已超支！", percentage));
            warnings.add(warning);
        } else if (percentage >= 80) {
            Map<String, String> warning = new HashMap<>();
            warning.put("level", "warning");
            warning.put("message", String.format("本月总支出已达到预算的%d%%，请注意控制支出", percentage));
            warnings.add(warning);
        }
        
        result.put("hasWarning", !warnings.isEmpty());
        result.put("warnings", warnings);
        
        return result;
    }
    
    private String getBudgetStatus(int percentage) {
        if (percentage >= 100) {
            return "danger";
        } else if (percentage >= 80) {
            return "warning";
        }
        return "normal";
    }
}
