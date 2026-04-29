package com.example.bike.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.bike.entity.UserCoupon;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserCouponMapper extends BaseMapper<UserCoupon> {
    List<UserCoupon> selectByUserId(@Param("userId") Long userId, @Param("status") Integer status);
    UserCoupon selectByUserIdAndCouponId(@Param("userId") Long userId, @Param("couponId") Long couponId);
}