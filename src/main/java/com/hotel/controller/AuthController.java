package com.hotel.controller;

import com.hotel.dto.LoginRequest;
import com.hotel.dto.LoginResponse;
import com.hotel.dto.Result;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/auth")
public class AuthController {
    
    // 默认账号密码
    private static final String DEFAULT_USERNAME = "admin";
    private static final String DEFAULT_PASSWORD = "123456";
    
    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest request) {
        if (DEFAULT_USERNAME.equals(request.getUsername()) && 
            DEFAULT_PASSWORD.equals(request.getPassword())) {
            
            // 生成简单的token（实际项目中应使用JWT）
            String token = UUID.randomUUID().toString().replace("-", "");
            LoginResponse response = new LoginResponse(token, DEFAULT_USERNAME, "管理员");
            return Result.success("登录成功", response);
        }
        
        return Result.error(401, "用户名或密码错误");

    }
    
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success("退出成功", null);
    }
    
    @GetMapping("/info")
    public Result<LoginResponse> getInfo() {
        // 简单实现，实际项目中应从token获取用户信息
        LoginResponse response = new LoginResponse("", DEFAULT_USERNAME, "管理员");
        return Result.success(response);
    }
}

