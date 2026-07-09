package com.lfc.new_community.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("camera")
public class Camera {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String location;

    private String type;

    private String model;

    private String ip;

    private Integer status;

    private LocalDateTime lastOnline;

    @TableLogic
    private Integer deleted;

    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    public String getCameraName() {
        return this.name;
    }

    public void setCameraName(String cameraName) {
        this.name = cameraName;
    }
}
