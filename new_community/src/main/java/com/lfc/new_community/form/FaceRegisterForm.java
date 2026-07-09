package com.lfc.new_community.form;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class FaceRegisterForm {

    private Long personId;

    private Long id;

    @NotBlank(message = "姓名不能为空")
    private String name;

    private String personName;

    private String userType;

    private String building;

    private String faceId;

    private MultipartFile faceImg;

    private String faceImgBase64;
}
