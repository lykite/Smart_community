package com.lfc.new_community.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("visitor")
public class Visitor {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String visitorName;

    private String visitorPhone;

    private String idCard;

    private String visitType;

    private String visitPerson;

    private String visitBuilding;

    private String visitReason;

    private String visitCode;

    private String tempQr;

    private LocalDateTime visitTime;

    private LocalDateTime leaveTime;

    private String status;

    private String operator;

    public String getPhone() {
        return this.visitorPhone;
    }

    public void setPhone(String phone) {
        this.visitorPhone = phone;
    }

    public LocalDateTime getCreateTime() {
        return this.visitTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.visitTime = createTime;
    }
}
