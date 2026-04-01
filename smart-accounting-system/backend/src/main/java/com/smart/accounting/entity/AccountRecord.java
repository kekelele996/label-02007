package com.smart.accounting.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("account_record")
public class AccountRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private Long categoryId;
    
    private BigDecimal amount;
    
    /** 类型: 1-收入 2-支出 */
    private Integer type;
    
    private String remark;
    
    private LocalDate recordDate;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
    
    /** 分类名称 - 非数据库字段 */
    @TableField(exist = false)
    private String categoryName;
    
    /** 分类图标 - 非数据库字段 */
    @TableField(exist = false)
    private String categoryIcon;
}
