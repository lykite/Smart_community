package com.lfc.new_community.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("payment")
public class Payment {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long ownerId;

    private String ownerName;

    private String buildingInfo;

    private String type;

    private BigDecimal amount;

    private String period;

    private LocalDate deadline;

    private LocalDateTime payTime;

    private String status;

    private String operator;

    @TableLogic
    private Integer deleted;

    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String payMethod;

    public String getHouseNo() {
        return this.buildingInfo;
    }

    public void setHouseNo(String houseNo) {
        this.buildingInfo = houseNo;
    }
}
