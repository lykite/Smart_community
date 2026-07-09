package com.lfc.new_community.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lfc.new_community.entity.Camera;
import com.lfc.new_community.form.CameraListForm;
import com.lfc.new_community.vo.CameraVO;

public interface CameraService extends IService<Camera> {

    IPage<CameraVO> pageList(CameraListForm form);

    boolean switchStatus(Long id, Integer status);
}
