package com.lfc.new_community.form;

import lombok.Data;

@Data
public class VisitorListForm {

    private Integer pageNum = 1;

    private Integer pageSize = 10;

    private String visitorName;

    private String phone;

    private String visitCode;

    private String visitPerson;

    private String status;

    public Integer getPageNo() {
        return this.pageNum;
    }

    public void setPageNo(Integer pageNo) {
        this.pageNum = pageNo;
    }
}
