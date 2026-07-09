package com.lfc.new_community.form;

import lombok.Data;

@Data
public class UserListForm {

    private Integer pageNum = 1;

    private Integer pageSize = 10;

    private String username;

    private String nickname;

    private String phone;

    private Integer status;

    public Integer getPageNo() {
        return this.pageNum;
    }

    public void setPageNo(Integer pageNo) {
        this.pageNum = pageNo;
    }
}
