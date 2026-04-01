package com.smart.accounting.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smart.accounting.entity.Budget;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BudgetMapper extends BaseMapper<Budget> {
}
