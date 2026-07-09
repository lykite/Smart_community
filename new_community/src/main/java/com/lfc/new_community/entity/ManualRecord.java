package com.lfc.new_community.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("manual_record")
public class ManualRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String deviceName;

    private String userName;

    private String userType;

    private String idCard;

    private String phone;

    private String reason;

    private LocalDateTime passTime;

    private String direction;

    private String operator;
}
