package com.lfc.new_community.form;

import lombok.Data;

@Data
public class PersonListForm {

    private Integer pageNum = 1;

    private Integer pageSize = 10;

    private String name;

    private String phone;

    private String idCard;

    private String building;

    private Integer status;

    private Integer type;

    public Integer getPageNo() {
        return this.pageNum;
    }

    public void setPageNo(Integer pageNo) {
        this.pageNum = pageNo;
    }
}
