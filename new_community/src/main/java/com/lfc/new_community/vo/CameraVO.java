package com.lfc.new_community.vo;

import com.lfc.new_community.entity.Camera;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class CameraVO extends Camera {

    private String onlineDesc;
}
