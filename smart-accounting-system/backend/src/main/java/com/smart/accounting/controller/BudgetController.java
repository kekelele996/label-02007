package com.smart.accounting.controller;

import com.smart.accounting.common.Result;
import com.smart.accounting.dto.BudgetRequest;
import com.smart.accounting.entity.Budget;
import com.smart.accounting.service.BudgetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/budgets")
@RequiredArgsConstructor
public class BudgetController {
    
    private final BudgetService budgetService;
    
    /**
     * 查询预算列表
     * @param budgetMonth 预算月份（可选，格式：2024-01）
     * @return 预算列表
     */
    @GetMapping
    public Result<List<Budget>> getBudgets(@RequestParam(required = false) String budgetMonth) {
        return Result.success(budgetService.getBudgets(budgetMonth));
    }
    
    /**
     * 查询单个预算详情
     * @param id 预算ID
     * @return 预算详情
     */
    @GetMapping("/{id}")
    public Result<Budget> getBudgetById(@PathVariable Long id) {
        return Result.success(budgetService.getBudgetById(id));
    }
    
    /**
     * 创建预算
     * @param request 预算请求参数
     * @return 创建后的预算信息
     */
    @PostMapping
    public Result<Budget> createBudget(@Valid @RequestBody BudgetRequest request) {
        return Result.success(budgetService.createBudget(request));
    }
    
    /**
     * 更新预算
     * @param id 预算ID
     * @param request 预算请求参数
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
     * 查询指定月份的预算执行进度
     * @param budgetMonth 预算月份（格式：2024-01）
     * @return 预算执行进度，包含总预算和各分类预算的使用情况
     */
    @GetMapping("/progress")
    public Result<Map<String, Object>> getBudgetProgress(@RequestParam String budgetMonth) {
        return Result.success(budgetService.getBudgetProgress(budgetMonth));
    }
    
    /**
     * 记账前检查预算预警
     * @param recordDate 记账日期
     * @param categoryId 分类ID
     * @param amount 记账金额
     * @return 预算预警信息，包含预警级别和提示消息
     */
    @GetMapping("/check-warning")
    public Result<Map<String, Object>> checkBudgetWarning(
            @RequestParam String recordDate,
            @RequestParam Long categoryId,
            @RequestParam BigDecimal amount) {
        return Result.success(budgetService.checkBudgetWarning(recordDate, categoryId, amount));
    }
}
