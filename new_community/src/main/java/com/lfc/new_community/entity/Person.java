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
@TableName("person")
public class Person {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String gender;

    private Integer age;

    private String phone;

    private String idCard;

    private String building;

    private String unit;

    private String room;

    private Integer householdSize;

    private LocalDate moveInDate;

    private String avatar;

    private String faceId;

    private Integer status;

    /** 经度（百度坐标系 BD09），为空时使用小区中心+楼栋偏移 */
    @TableField("longitude")
    private BigDecimal longitude;

    /** 纬度（百度坐标系 BD09），为空时使用小区中心+楼栋偏移 */
    @TableField("latitude")
    private BigDecimal latitude;

    @TableLogic
    private Integer deleted;

    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private Integer type = 1;
}
