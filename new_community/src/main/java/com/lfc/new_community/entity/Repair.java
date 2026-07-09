package com.lfc.new_community.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("repair")
public class Repair {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String applicantName;

    private String applicantPhone;

    private String buildingInfo;

    private String type;

    private String description;

    private String priority;

    private String status;

    private String images;

    private String handler;

    private LocalDateTime finishTime;

    private String finishRemark;

    @TableLogic
    private Integer deleted;

    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private Long handlerId;

    @TableField(exist = false)
    private LocalDateTime assignTime;

    public String getReporterName() {
        return this.applicantName;
    }

    public void setReporterName(String reporterName) {
        this.applicantName = reporterName;
    }

    public String getRemark() {
        return this.finishRemark;
    }

    public void setRemark(String remark) {
        this.finishRemark = remark;
    }

    public String getHandlerName() {
        return this.handler;
    }

    public void setHandlerName(String handlerName) {
        this.handler = handlerName;
    }
}
