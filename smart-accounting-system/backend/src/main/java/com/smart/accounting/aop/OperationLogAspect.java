package com.smart.accounting.aop;

import com.smart.accounting.util.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * 操作日志切面
 */
@Slf4j
@Aspect
@Component
public class OperationLogAspect {
    
    @Around("@annotation(operationLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperationLog operationLog) throws Throwable {
        long startTime = System.currentTimeMillis();
        Long userId = UserContext.getUserId();
        String module = operationLog.module();
        String operation = operationLog.operation();
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();
        
        log.info("[操作日志] 开始 - 用户:{}, 模块:{}, 操作:{}, 方法:{}, 参数:{}", 
                userId, module, operation, methodName, Arrays.toString(args));
        
        try {
            Object result = joinPoint.proceed();
            long costTime = System.currentTimeMillis() - startTime;
            log.info("[操作日志] 成功 - 用户:{}, 模块:{}, 操作:{}, 耗时:{}ms", 
                    userId, module, operation, costTime);
            return result;
        } catch (Exception e) {
            long costTime = System.currentTimeMillis() - startTime;
            log.error("[操作日志] 失败 - 用户:{}, 模块:{}, 操作:{}, 耗时:{}ms, 异常:{}", 
                    userId, module, operation, costTime, e.getMessage());
            throw e;
        }
    }
}
