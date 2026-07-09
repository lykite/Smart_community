package com.lfc.new_community.form;

import lombok.Data;

@Data
public class FaceListForm {

    private String name;

    private String building;

    private String userType;

    private Integer status;

    private Long pageNo;

    private Long pageSize;

    public String getPersonName() {
        return this.name;
    }

    public void setPersonName(String personName) {
        this.name = personName;
    }
}
