package com.lfc.new_community.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("in_out_record")
public class InOutRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String deviceName;

    private String userName;

    private String userType;

    private String passType;

    private LocalDateTime passTime;

    private String direction;

    private String status;

    private String photo;

    public String getGateName() {
        return this.deviceName;
    }

    public void setGateName(String gateName) {
        this.deviceName = gateName;
    }

    public LocalDateTime getCreateTime() {
        return this.passTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.passTime = createTime;
    }

    public String getPersonName() {
        return this.userName;
    }

    public void setPersonName(String personName) {
        this.userName = personName;
    }
}
