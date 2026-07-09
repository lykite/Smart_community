package com.lfc.new_community.form;

import lombok.Data;

@Data
public class HouseListForm {

    private String building;

    private String unit;

    private String roomNo;

    private String ownerName;

    private String status;

    private Long pageNo;

    private Long pageSize;
}
