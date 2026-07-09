package com.lfc.new_community.form;

import lombok.Data;

@Data
public class FaceVerifyListForm {
    private Integer result;
    private String matchedPersonName;
    private Long pageNo;
    private Long pageSize;
}
