package com.smart.accounting.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CategoryRequest {
    @NotBlank(message = "分类名称不能为空")
    private String name;
    
    private String icon;
    
    @NotNull(message = "类型不能为空")
    private Integer type;
    
    private Integer sortOrder;
}
