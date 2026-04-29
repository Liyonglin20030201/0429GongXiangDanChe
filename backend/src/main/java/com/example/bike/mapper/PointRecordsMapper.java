package com.example.bike.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.bike.entity.PointRecords;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PointRecordsMapper extends BaseMapper<PointRecords> {
    List<PointRecords> selectByUserId(@Param("userId") Long userId, @Param("page") int page, @Param("size") int size);
    int countByUserId(@Param("userId") Long userId);
}