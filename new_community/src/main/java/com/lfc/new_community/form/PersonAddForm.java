package com.lfc.new_community.form;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

@Data
public class PersonAddForm {

    @NotBlank(message = "姓名不能为空")
    private String name;

    @NotBlank(message = "性别不能为空")
    private String gender;

    @NotBlank(message = "手机号不能为空")
    private String phone;

    @NotBlank(message = "楼栋不能为空")
    private String building;

    @NotBlank(message = "单元不能为空")
    private String unit;

    @NotBlank(message = "房间号不能为空")
    private String room;

    private Integer age;

    private String idCard;

    private Integer householdSize;

    private LocalDate moveInDate;

    private MultipartFile faceImg;
}
