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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
                .orderByDesc(Budget::getBudgetMonth);
        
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
    
    public Map<String, Object> getBudgetProgress(String budgetMonth) {
        Long userId = UserContext.getUserId();
        
        LambdaQueryWrapper<Budget> budgetWrapper = new LambdaQueryWrapper<Budget>()
                .eq(Budget::getUserId, userId)
                .eq(Budget::getBudgetMonth, budgetMonth)
                .isNull(Budget::getCategoryId);
        
        Budget totalBudget = budgetMapper.selectOne(budgetWrapper);
        
        LocalDate startDate = LocalDate.parse(budgetMonth + "-01");
        LocalDate endDate = startDate.plusMonths(1).minusDays(1);
        
        LambdaQueryWrapper<AccountRecord> recordWrapper = new LambdaQueryWrapper<AccountRecord>()
                .eq(AccountRecord::getUserId, userId)
                .eq(AccountRecord::getType, 2)
                .ge(AccountRecord::getRecordDate, startDate)
                .le(AccountRecord::getRecordDate, endDate);
        
        List<AccountRecord> records = recordMapper.selectList(recordWrapper);
        BigDecimal totalExpense = records.stream()
                .map(AccountRecord::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        Map<String, Object> result = new HashMap<>();
        result.put("budgetMonth", budgetMonth);
        result.put("totalExpense", totalExpense);
        
        if (totalBudget != null) {
            result.put("budgetAmount", totalBudget.getAmount());
            result.put("remaining", totalBudget.getAmount().subtract(totalExpense));
            BigDecimal percentage = totalBudget.getAmount().compareTo(BigDecimal.ZERO) > 0
                    ? totalExpense.multiply(new BigDecimal("100")).divide(totalBudget.getAmount(), 2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;
            result.put("percentage", percentage);
            
            if (percentage.compareTo(new BigDecimal("100")) >= 0) {
                result.put("status", "OVER");
            } else if (percentage.compareTo(new BigDecimal("80")) >= 0) {
                result.put("status", "WARNING");
            } else {
                result.put("status", "NORMAL");
            }
        } else {
            result.put("budgetAmount", null);
            result.put("remaining", null);
            result.put("percentage", null);
            result.put("status", "NO_BUDGET");
        }
        
        return result;
    }
    
    @OperationLog(module = "预算管理", operation = "新增预算")
    public Budget createBudget(BudgetRequest request) {
        Long userId = UserContext.getUserId();
        
        LambdaQueryWrapper<Budget> wrapper = new LambdaQueryWrapper<Budget>()
                .eq(Budget::getUserId, userId)
                .eq(Budget::getBudgetMonth, request.getBudgetMonth())
                .eq(request.getCategoryId() != null, Budget::getCategoryId, request.getCategoryId())
                .isNull(request.getCategoryId() == null, Budget::getCategoryId);
        
        Budget existing = budgetMapper.selectOne(wrapper);
        if (existing != null) {
            throw new BusinessException(ErrorCode.BUDGET_ALREADY_EXISTS);
        }
        
        Budget budget = new Budget();
        budget.setUserId(userId);
        budget.setCategoryId(request.getCategoryId());
        budget.setBudgetMonth(request.getBudgetMonth());
        budget.setAmount(request.getAmount());
        
        budgetMapper.insert(budget);
        log.info("创建预算: userId={}, budgetId={}, month={}, amount={}", 
                userId, budget.getId(), request.getBudgetMonth(), request.getAmount());
        return budget;
    }
    
    @OperationLog(module = "预算管理", operation = "修改预算")
    public Budget updateBudget(Long id, BudgetRequest request) {
        Long userId = UserContext.getUserId();
        Budget budget = budgetMapper.selectById(id);
        
        if (budget == null || !budget.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.BUDGET_NOT_FOUND);
        }
        
        budget.setAmount(request.getAmount());
        
        budgetMapper.updateById(budget);
        log.info("更新预算: userId={}, budgetId={}, month={}, newAmount={}", 
                userId, id, budget.getBudgetMonth(), request.getAmount());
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
        log.info("删除预算: userId={}, budgetId={}, month={}", userId, id, budget.getBudgetMonth());
    }
    
    public Map<String, Object> checkBudgetWarning(String recordMonth, BigDecimal newExpense) {
        Long userId = UserContext.getUserId();
        Map<String, Object> result = getBudgetProgress(recordMonth);
        
        if (result.get("budgetAmount") != null) {
            BigDecimal budgetAmount = (BigDecimal) result.get("budgetAmount");
            BigDecimal totalExpense = (BigDecimal) result.get("totalExpense");
            BigDecimal newTotal = totalExpense.add(newExpense);
            BigDecimal newPercentage = budgetAmount.compareTo(BigDecimal.ZERO) > 0
                    ? newTotal.multiply(new BigDecimal("100")).divide(budgetAmount, 2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;
            
            result.put("newTotal", newTotal);
            result.put("newPercentage", newPercentage);
            
            BigDecimal oldPercentage = (BigDecimal) result.get("percentage");
            
            if (newPercentage.compareTo(new BigDecimal("100")) >= 0 && oldPercentage.compareTo(new BigDecimal("100")) < 0) {
                result.put("warningType", "OVER");
            } else if (newPercentage.compareTo(new BigDecimal("80")) >= 0 && oldPercentage.compareTo(new BigDecimal("80")) < 0) {
                result.put("warningType", "WARNING");
            } else {
                result.put("warningType", "NONE");
            }
        } else {
            result.put("warningType", "NONE");
        }
        
        return result;
    }
}
