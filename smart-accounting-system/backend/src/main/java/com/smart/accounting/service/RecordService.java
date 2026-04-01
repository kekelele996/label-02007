package com.smart.accounting.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smart.accounting.aop.OperationLog;
import com.smart.accounting.common.ErrorCode;
import com.smart.accounting.common.PageResult;
import com.smart.accounting.dto.RecordQueryRequest;
import com.smart.accounting.dto.RecordRequest;
import com.smart.accounting.entity.AccountRecord;
import com.smart.accounting.exception.BusinessException;
import com.smart.accounting.mapper.AccountRecordMapper;
import com.smart.accounting.util.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecordService {
    
    private final AccountRecordMapper recordMapper;
    
    public PageResult<AccountRecord> getRecords(RecordQueryRequest request) {
        Long userId = UserContext.getUserId();
        Page<AccountRecord> page = new Page<>(request.getCurrent(), request.getSize());
        
        IPage<AccountRecord> result = recordMapper.selectPageWithCategory(
                page, userId, request.getType(), request.getCategoryId(),
                request.getStartDate(), request.getEndDate());
        
        return PageResult.of(result);
    }
    
    public AccountRecord getRecordById(Long id) {
        Long userId = UserContext.getUserId();
        AccountRecord record = recordMapper.selectById(id);
        
        if (record == null || !record.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.RECORD_NOT_FOUND);
        }
        return record;
    }
    
    @OperationLog(module = "记账管理", operation = "新增记录")
    public AccountRecord createRecord(RecordRequest request) {
        Long userId = UserContext.getUserId();
        
        AccountRecord record = new AccountRecord();
        record.setUserId(userId);
        record.setCategoryId(request.getCategoryId());
        record.setAmount(request.getAmount());
        record.setType(request.getType());
        record.setRemark(request.getRemark());
        record.setRecordDate(request.getRecordDate());
        
        recordMapper.insert(record);
        log.info("创建记账记录: userId={}, recordId={}, amount={}, type={}", 
                userId, record.getId(), request.getAmount(), request.getType() == 1 ? "收入" : "支出");
        return record;
    }
    
    @OperationLog(module = "记账管理", operation = "修改记录")
    public AccountRecord updateRecord(Long id, RecordRequest request) {
        Long userId = UserContext.getUserId();
        AccountRecord record = recordMapper.selectById(id);
        
        if (record == null || !record.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.RECORD_NOT_FOUND);
        }
        
        BigDecimal oldAmount = record.getAmount();
        record.setCategoryId(request.getCategoryId());
        record.setAmount(request.getAmount());
        record.setType(request.getType());
        record.setRemark(request.getRemark());
        record.setRecordDate(request.getRecordDate());
        
        recordMapper.updateById(record);
        log.info("更新记账记录: userId={}, recordId={}, 原金额={}, 新金额={}", 
                userId, id, oldAmount, request.getAmount());
        return record;
    }
    
    @OperationLog(module = "记账管理", operation = "删除记录")
    public void deleteRecord(Long id) {
        Long userId = UserContext.getUserId();
        AccountRecord record = recordMapper.selectById(id);
        
        if (record == null || !record.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.RECORD_NOT_FOUND);
        }
        
        recordMapper.deleteById(id);
        log.info("删除记账记录: userId={}, recordId={}, amount={}", userId, id, record.getAmount());
    }
    
    public Map<String, Object> getSummary(LocalDate startDate, LocalDate endDate) {
        Long userId = UserContext.getUserId();
        
        LambdaQueryWrapper<AccountRecord> wrapper = new LambdaQueryWrapper<AccountRecord>()
                .eq(AccountRecord::getUserId, userId);
        
        if (startDate != null) {
            wrapper.ge(AccountRecord::getRecordDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(AccountRecord::getRecordDate, endDate);
        }
        
        List<AccountRecord> records = recordMapper.selectList(wrapper);
        
        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;
        
        for (AccountRecord record : records) {
            if (record.getType() == 1) {
                totalIncome = totalIncome.add(record.getAmount());
            } else {
                totalExpense = totalExpense.add(record.getAmount());
            }
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("totalIncome", totalIncome);
        result.put("totalExpense", totalExpense);
        result.put("balance", totalIncome.subtract(totalExpense));
        return result;
    }
    
    public List<Map<String, Object>> getCategoryStatistics(Integer type, LocalDate startDate, LocalDate endDate) {
        Long userId = UserContext.getUserId();
        return recordMapper.selectCategoryStatistics(userId, type, startDate, endDate);
    }
    
    public List<Map<String, Object>> getTrendStatistics(LocalDate startDate, LocalDate endDate) {
        Long userId = UserContext.getUserId();
        return recordMapper.selectTrendStatistics(userId, startDate, endDate);
    }
}
