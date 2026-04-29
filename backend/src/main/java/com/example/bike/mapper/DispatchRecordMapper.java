package com.example.bike.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.bike.entity.DispatchRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DispatchRecordMapper extends BaseMapper<DispatchRecord> {
    List<DispatchRecord> selectByTaskId(@Param("taskId") Long taskId);
}