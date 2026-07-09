package com.lfc.new_community.form;

import lombok.Data;

@Data
public class RepairListForm {

    private Integer pageNum = 1;

    private Integer pageSize = 10;

    private String title;

    private String reporterName;

    private String type;

    private String status;

    private String handler;

    public Integer getPageNo() {
        return this.pageNum;
    }

    public void setPageNo(Integer pageNo) {
        this.pageNum = pageNo;
    }
}
