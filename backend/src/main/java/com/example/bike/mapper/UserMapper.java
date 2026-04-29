package com.example.bike.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.bike.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
