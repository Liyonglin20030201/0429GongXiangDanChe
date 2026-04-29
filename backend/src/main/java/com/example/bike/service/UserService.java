package com.example.bike.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.bike.entity.User;

import java.math.BigDecimal;

public interface UserService extends IService<User> {

    User login(String username, String password);

    User register(User user);

    User getByUsername(String username);

    Page<User> pageUsers(Integer page, Integer size, String username, String realName, Integer userType, Integer status);

    boolean recharge(Long userId, BigDecimal amount);

    boolean updatePassword(Long userId, String oldPassword, String newPassword);
}
