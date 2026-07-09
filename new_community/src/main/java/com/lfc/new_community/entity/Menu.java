package com.lfc.new_community.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@TableName("sys_menu")
public class Menu {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String path;

    private String component;

    private String redirect;

    private String permission;

    private Integer type;

    private String icon;

    private Integer sort;

    private Long parentId;

    private Integer visible;

    private Integer status;

    @TableLogic
    private Integer deleted;

    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private List<Menu> children = new ArrayList<>();

    public String getMenuName() {
        return this.name;
    }

    public void setMenuName(String menuName) {
        this.name = menuName;
    }

    public String getMenuCode() {
        return this.permission != null ? this.permission : this.path;
    }

    public void setMenuCode(String menuCode) {
        this.permission = menuCode;
    }

    public Integer getMenuType() {
        return this.type;
    }

    public void setMenuType(Integer menuType) {
        this.type = menuType;
    }
}
