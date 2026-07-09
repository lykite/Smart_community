package com.lfc.new_community.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lfc.new_community.entity.Face;
import com.lfc.new_community.form.FaceListForm;
import com.lfc.new_community.form.FaceRegisterForm;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

public interface FaceService extends IService<Face> {

    IPage<Face> pageList(FaceListForm form);

    Long register(FaceRegisterForm form);

    boolean removeFace(Long id);

    String uploadFaceImg(MultipartFile file);

    Map<String, Object> syncAllToTencent();
}
