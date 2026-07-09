package com.lfc.new_community.form;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class HouseAddForm {

    @NotBlank(message = "楼栋不能为空")
    private String building;

    @NotBlank(message = "单元不能为空")
    private String unit;

    @NotBlank(message = "房间号不能为空")
    private String room;

    private BigDecimal area;

    private String type;

    private Integer floor;

    private Integer totalFloor;

    private Long ownerId;

    private String ownerName;

    private String status;
}
