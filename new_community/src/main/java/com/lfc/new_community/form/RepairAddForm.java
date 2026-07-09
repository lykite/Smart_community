package com.lfc.new_community.form;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class RepairAddForm {

    @NotBlank(message = "标题不能为空")
    private String title;

    @NotBlank(message = "申请人姓名不能为空")
    private String applicantName;

    @NotBlank(message = "申请人手机号不能为空")
    private String applicantPhone;

    @NotBlank(message = "楼栋信息不能为空")
    private String buildingInfo;

    @NotBlank(message = "报修类型不能为空")
    private String type;

    @NotBlank(message = "优先级不能为空")
    private String priority;

    private String description;

    private MultipartFile[] images;
}
