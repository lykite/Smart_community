package com.lfc.new_community.form;

import lombok.Data;

@Data
public class CameraListForm {

    private String name;

    private String location;

    private String type;

    private Integer status;

    private Long pageNo;

    private Long pageSize;

    public String getCameraName() {
        return this.name;
    }

    public void setCameraName(String cameraName) {
        this.name = cameraName;
    }
}
