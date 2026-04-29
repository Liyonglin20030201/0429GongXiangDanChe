package com.example.bike.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("abnormal_records")
public class AbnormalRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private Long userId;

    private Long bikeId;

    private Long stationId;

    private Integer abnormalType;

    private String description;

    private String imageUrls;

    private Integer status;

    private Long handlerId;

    private String handleResult;

    private LocalDateTime handleTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private String userRealName;

    @TableField(exist = false)
    private String bikeCode;

    @TableField(exist = false)
    private String stationName;

    @TableField(exist = false)
    private String handlerName;

    @TableField(exist = false)
    private String abnormalTypeName;

    public String getAbnormalTypeName() {
        if (abnormalType == null) return "";
        switch (abnormalType) {
            case 1:
                return "车辆故障";
            case 2:
                return "还车异常";
            case 3:
                return "其他异常";
            default:
                return "未知";
        }
    }

    @TableField(exist = false)
    private String statusName;

    public String getStatusName() {
        if (status == null) return "";
        switch (status) {
            case 0:
                return "待处理";
            case 1:
                return "处理中";
            case 2:
                return "已解决";
            case 3:
                return "已驳回";
            default:
                return "未知";
        }
    }
}
