package com.smart.accounting.controller;

import com.smart.accounting.common.Result;
import com.smart.accounting.dto.BudgetRequest;
import com.smart.accounting.entity.Budget;
import com.smart.accounting.service.BudgetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/budgets")
@RequiredArgsConstructor
public class BudgetController {
    
    private final BudgetService budgetService;
    
    /**
     * 查询预算列表
     * @param budgetMonth 预算月份（可选，不传则查询所有）
     * @return 预算列表
     */
    @GetMapping
    public Result<List<Budget>> getBudgets(@RequestParam(required = false) String budgetMonth) {
        return Result.success(budgetService.getBudgets(budgetMonth));
    }
    
    /**
     * 根据ID查询预算详情
     * @param id 预算ID
     * @return 预算详情
     */
    @GetMapping("/{id}")
    public Result<Budget> getBudgetById(@PathVariable Long id) {
        return Result.success(budgetService.getBudgetById(id));
    }
    
    /**
     * 查询指定月份的预算执行进度
     * @param budgetMonth 预算月份，格式：yyyy-MM
     * @return 预算进度数据，包含预算总额、已支出、剩余金额、百分比和状态
     */
    @GetMapping("/progress")
    public Result<Map<String, Object>> getBudgetProgress(@RequestParam String budgetMonth) {
        return Result.success(budgetService.getBudgetProgress(budgetMonth));
    }
    
    /**
     * 创建新预算
     * @param request 预算创建请求参数
     * @return 创建后的预算信息
     */
    @PostMapping
    public Result<Budget> createBudget(@Valid @RequestBody BudgetRequest request) {
        return Result.success(budgetService.createBudget(request));
    }
    
    /**
     * 更新预算
     * @param id 预算ID
     * @param request 预算更新请求参数
     * @return 更新后的预算信息
     */
    @PutMapping("/{id}")
    public Result<Budget> updateBudget(@PathVariable Long id, @Valid @RequestBody BudgetRequest request) {
        return Result.success(budgetService.updateBudget(id, request));
    }
    
    /**
     * 删除预算
     * @param id 预算ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteBudget(@PathVariable Long id) {
        budgetService.deleteBudget(id);
        return Result.success();
    }
    
    /**
     * 检查新增支出后的预算预警状态
     * @param recordMonth 记账月份，格式：yyyy-MM
     * @param newExpense 新增支出金额
     * @return 预算预警信息
     */
    @PostMapping("/check-warning")
    public Result<Map<String, Object>> checkBudgetWarning(
            @RequestParam String recordMonth,
            @RequestParam java.math.BigDecimal newExpense) {
        return Result.success(budgetService.checkBudgetWarning(recordMonth, newExpense));
    }
}
