package com.example.bike.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.bike.entity.Bike;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BikeMapper extends BaseMapper<Bike> {
}
