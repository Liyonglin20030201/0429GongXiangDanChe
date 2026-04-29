package com.example.bike.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("users")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    private String password;

    private String realName;

    private Integer userType;

    private String phone;

    private String email;

    private String department;

    private BigDecimal balance;

    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private String userTypeName;

    public String getUserTypeName() {
        if (userType == null) return "";
        switch (userType) {
            case 1:
                return "学生";
            case 2:
                return "教职工";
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
                return "禁用";
            case 1:
                return "正常";
            default:
                return "未知";
        }
    }
}
