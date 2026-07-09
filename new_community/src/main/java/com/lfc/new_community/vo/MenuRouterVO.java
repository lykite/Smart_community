package com.lfc.new_community.vo;

import lombok.Data;

import java.util.List;

@Data
public class MenuRouterVO {

    private String name;

    private String path;

    private String component;

    private String redirect;

    private MetaVO meta;

    private List<ChildMenuRouterVO> children;
}
