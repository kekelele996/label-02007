package com.smart.accounting.controller;

import com.smart.accounting.common.PageResult;
import com.smart.accounting.common.Result;
import com.smart.accounting.dto.RecordQueryRequest;
import com.smart.accounting.dto.RecordRequest;
import com.smart.accounting.entity.AccountRecord;
import com.smart.accounting.service.RecordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/records")
@RequiredArgsConstructor
public class RecordController {
    
    private final RecordService recordService;
    
    @GetMapping
    public Result<PageResult<AccountRecord>> getRecords(RecordQueryRequest request) {
        return Result.success(recordService.getRecords(request));
    }
    
    @PostMapping
    public Result<AccountRecord> createRecord(@Valid @RequestBody RecordRequest request) {
        return Result.success(recordService.createRecord(request));
    }
    
    @PutMapping("/{id}")
    public Result<AccountRecord> updateRecord(@PathVariable Long id, @Valid @RequestBody RecordRequest request) {
        return Result.success(recordService.updateRecord(id, request));
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteRecord(@PathVariable Long id) {
        recordService.deleteRecord(id);
        return Result.success();
    }
}
