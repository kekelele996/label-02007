package com.smart.accounting.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class BudgetRequest {
    private Long categoryId;
    
    @NotNull(message = "预算月份不能为空")
    private String budgetMonth;
    
    @NotNull(message = "预算金额不能为空")
    private BigDecimal amount;
}
