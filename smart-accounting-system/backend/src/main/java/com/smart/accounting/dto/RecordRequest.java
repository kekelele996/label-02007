package com.smart.accounting.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class RecordRequest {
    @NotNull(message = "分类不能为空")
    private Long categoryId;
    
    @NotNull(message = "金额不能为空")
    @DecimalMin(value = "0.01", message = "金额必须大于0")
    private BigDecimal amount;
    
    @NotNull(message = "类型不能为空")
    private Integer type;
    
    private String remark;
    
    @NotNull(message = "日期不能为空")
    private LocalDate recordDate;
}
