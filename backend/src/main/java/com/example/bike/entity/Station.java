package com.example.bike.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("stations")
public class Station implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String stationName;

    private String stationCode;

    private String locationDetail;

    private BigDecimal longitude;

    private BigDecimal latitude;

    private Integer totalCapacity;

    private Integer availableSpots;

    private Integer availableBikes;

    private Integer status;

    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private String statusName;

    public String getStatusName() {
        if (status == null) return "";
        switch (status) {
            case 0:
                return "关闭";
            case 1:
                return "开放";
            default:
                return "未知";
        }
    }

    @TableField(exist = false)
    private Integer usedSpots;

    public Integer getUsedSpots() {
        if (totalCapacity == null || availableSpots == null) return 0;
        return totalCapacity - availableSpots;
    }
}
