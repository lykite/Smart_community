package com.lfc.new_community.vo;

import lombok.Data;

@Data
public class MetaVO {

    private String title;

    private String icon;

    private Boolean hidden = false;

    private Boolean alwaysShow = false;
}
