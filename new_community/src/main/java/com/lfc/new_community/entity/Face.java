package com.lfc.new_community.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("face")
public class Face {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long personId;

    private String name;

    private String userType;

    private String building;

    private String faceId;

    private String faceImg;

    private LocalDateTime registerTime;

    private Integer status;

    private LocalDateTime lastUseTime;

    @TableLogic
    private Integer deleted;

    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    public String getPersonName() {
        return this.name;
    }

    public void setPersonName(String personName) {
        this.name = personName;
    }

    public String getFaceUrl() {
        return this.faceImg;
    }

    public void setFaceUrl(String faceUrl) {
        this.faceImg = faceUrl;
    }
}
