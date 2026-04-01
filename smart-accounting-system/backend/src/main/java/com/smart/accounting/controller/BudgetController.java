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
     * 根据月份获取预算列表
     * @param budgetMonth 预算月份 (格式: YYYY-MM)
     * @return 预算列表
     */
    @GetMapping
    public Result<List<Budget>> getBudgetsByMonth(@RequestParam String budgetMonth) {
        return Result.success(budgetService.getBudgetsByMonth(budgetMonth));
    }

    /**
     * 根据ID获取预算详情
     * @param id 预算ID
     * @return 预算详情
     */
    @GetMapping("/{id}")
    public Result<Budget> getBudgetById(@PathVariable Long id) {
        return Result.success(budgetService.getBudgetById(id));
    }

    /**
     * 获取指定月份的预算状态（包括总预算和分类预算的使用情况）
     * @param budgetMonth 预算月份 (格式: YYYY-MM)
     * @return 预算状态信息
     */
    @GetMapping("/status")
    public Result<Map<String, Object>> getBudgetStatus(@RequestParam String budgetMonth) {
        return Result.success(budgetService.getBudgetStatus(budgetMonth));
    }

    /**
     * 记账前检查预算状态
     * @param categoryId 分类ID
     * @param amount 金额
     * @param recordDate 记账日期
     * @return 预算检查结果，包含是否需要预警和预警信息
     */
    @GetMapping("/check")
    public Result<Map<String, Object>> checkBudgetBeforeCreate(
            @RequestParam Long categoryId,
            @RequestParam java.math.BigDecimal amount,
            @RequestParam String recordDate) {
        return Result.success(budgetService.checkBudgetBeforeCreate(categoryId, amount, recordDate));
    }

    /**
     * 创建新预算
     * @param request 预算请求参数
     * @return 创建的预算
     */
    @PostMapping
    public Result<Budget> createBudget(@Valid @RequestBody BudgetRequest request) {
        return Result.success(budgetService.createBudget(request));
    }

    /**
     * 更新预算
     * @param id 预算ID
     * @param request 预算请求参数
     * @return 更新后的预算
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
}
