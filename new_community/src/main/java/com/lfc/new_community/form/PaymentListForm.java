package com.lfc.new_community.form;

import lombok.Data;

@Data
public class PaymentListForm {

    private Integer pageNum = 1;

    private Integer pageSize = 10;

    private Long ownerId;

    private String ownerName;

    private String houseNo;

    private String type;

    private String status;

    private String period;

    public Integer getPageNo() {
        return this.pageNum;
    }

    public void setPageNo(Integer pageNo) {
        this.pageNum = pageNo;
    }
}
