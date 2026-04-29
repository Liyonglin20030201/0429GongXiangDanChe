package com.example.bike.controller;

import com.example.bike.common.Result;
import com.example.bike.entity.User;
import com.example.bike.service.UserService;
import com.example.bike.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginForm) {
        String username = loginForm.get("username");
        String password = loginForm.get("password");
        
        User user = userService.login(username, password);
        if (user == null) {
            return Result.error("用户名或密码错误");
        }
        
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getUserType());
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", toUserInfo(user));
        
        return Result.success("登录成功", result);
    }

    @PostMapping("/register")
    public Result<Map<String, Object>> register(@RequestBody User user) {
        try {
            User registeredUser = userService.register(user);
            
            String token = jwtUtil.generateToken(registeredUser.getId(), registeredUser.getUsername(), registeredUser.getUserType());
            
            Map<String, Object> result = new HashMap<>();
            result.put("token", token);
            result.put("user", toUserInfo(registeredUser));
            
            return Result.success("注册成功", result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/info")
    public Result<Map<String, Object>> getUserInfo(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        if (token == null || !jwtUtil.validateToken(token)) {
            return Result.unauthorized();
        }
        
        Long userId = jwtUtil.getUserIdFromToken(token);
        User user = userService.getById(userId);
        
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        return Result.success(toUserInfo(user));
    }

    @PutMapping("/password")
    public Result<String> updatePassword(HttpServletRequest request, @RequestBody Map<String, String> passwordForm) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        if (token == null || !jwtUtil.validateToken(token)) {
            return Result.unauthorized();
        }
        
        Long userId = jwtUtil.getUserIdFromToken(token);
        String oldPassword = passwordForm.get("oldPassword");
        String newPassword = passwordForm.get("newPassword");
        
        try {
            userService.updatePassword(userId, oldPassword, newPassword);
            return Result.success("密码修改成功");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/recharge")
    public Result<BigDecimal> recharge(HttpServletRequest request, @RequestBody Map<String, BigDecimal> rechargeForm) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        if (token == null || !jwtUtil.validateToken(token)) {
            return Result.unauthorized();
        }
        
        Long userId = jwtUtil.getUserIdFromToken(token);
        BigDecimal amount = rechargeForm.get("amount");
        
        try {
            userService.recharge(userId, amount);
            User user = userService.getById(userId);
            return Result.success("充值成功", user.getBalance());
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    private Map<String, Object> toUserInfo(User user) {
        Map<String, Object> info = new HashMap<>();
        info.put("id", user.getId());
        info.put("username", user.getUsername());
        info.put("realName", user.getRealName());
        info.put("userType", user.getUserType());
        info.put("userTypeName", user.getUserTypeName());
        info.put("phone", user.getPhone());
        info.put("email", user.getEmail());
        info.put("department", user.getDepartment());
        info.put("balance", user.getBalance());
        info.put("status", user.getStatus());
        info.put("createdTime", user.getCreatedTime());
        return info;
    }
}
