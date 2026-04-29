package com.example.bike.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.bike.entity.UserPoints;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserPointsMapper extends BaseMapper<UserPoints> {
    UserPoints selectByUserId(@Param("userId") Long userId);
    int updatePoints(@Param("userId") Long userId, @Param("totalPoints") Integer totalPoints, @Param("availablePoints") Integer availablePoints);
}