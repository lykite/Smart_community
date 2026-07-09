package com.lfc.new_community.form;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InOutListForm {

    private String deviceName;

    private String userName;

    private String userType;

    private String passType;

    private String direction;

    private String status;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Long pageNo;

    private Long pageSize;

    public String getPersonName() {
        return this.userName;
    }

    public void setPersonName(String personName) {
        this.userName = personName;
    }

    public String getGateName() {
        return this.deviceName;
    }

    public void setGateName(String gateName) {
        this.deviceName = gateName;
    }
}
