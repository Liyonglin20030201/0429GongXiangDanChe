package com.example.bike.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.bike.entity.Coupon;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CouponMapper extends BaseMapper<Coupon> {
}