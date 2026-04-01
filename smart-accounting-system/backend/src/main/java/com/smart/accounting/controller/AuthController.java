package com.smart.accounting.controller;

import com.smart.accounting.aop.OperationLog;
import com.smart.accounting.common.Result;
import com.smart.accounting.dto.ChangePasswordRequest;
import com.smart.accounting.dto.LoginRequest;
import com.smart.accounting.dto.RegisterRequest;
import com.smart.accounting.dto.UpdateProfileRequest;
import com.smart.accounting.service.UserService;
import com.smart.accounting.util.UserContext;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final UserService userService;
    
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(userService.login(request));
    }
    
    @PostMapping("/register")
    public Result<Map<String, Object>> register(@Valid @RequestBody RegisterRequest request) {
        return Result.success(userService.register(request));
    }
    
    @GetMapping("/info")
    public Result<Map<String, Object>> getUserInfo() {
        return Result.success(userService.getUserInfo(UserContext.getUserId()));
    }
    
    @PutMapping("/profile")
    @OperationLog(module = "用户", operation = "修改资料")
    public Result<Map<String, Object>> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return Result.success(userService.updateProfile(UserContext.getUserId(), request));
    }
    
    @PutMapping("/password")
    @OperationLog(module = "用户", operation = "修改密码")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(UserContext.getUserId(), request);
        return Result.success();
    }
    
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }
}
