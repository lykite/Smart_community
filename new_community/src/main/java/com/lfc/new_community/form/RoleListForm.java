package com.lfc.new_community.form;

import lombok.Data;

@Data
public class RoleListForm {

    private Integer pageNum = 1;

    private Integer pageSize = 10;

    private String roleName;

    private String roleCode;

    private Integer status;

    public Integer getPageNo() {
        return this.pageNum;
    }

    public void setPageNo(Integer pageNo) {
        this.pageNum = pageNo;
    }
}
