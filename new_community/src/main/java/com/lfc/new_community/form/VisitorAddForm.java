package com.lfc.new_community.form;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VisitorAddForm {

    @NotBlank(message = "访客姓名不能为空")
    private String visitorName;

    @NotBlank(message = "访客手机号不能为空")
    private String visitorPhone;

    @NotBlank(message = "来访类型不能为空")
    private String visitType;

    @NotBlank(message = "受访人不能为空")
    private String visitPerson;

    @NotBlank(message = "受访楼栋不能为空")
    private String visitBuilding;

    @NotBlank(message = "来访事由不能为空")
    private String visitReason;

    private String idCard;
}
