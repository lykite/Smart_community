package com.lfc.new_community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lfc.new_community.entity.Camera;
import com.lfc.new_community.form.CameraListForm;
import com.lfc.new_community.mapper.CameraMapper;
import com.lfc.new_community.service.CameraService;
import com.lfc.new_community.vo.CameraVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CameraServiceImpl extends ServiceImpl<CameraMapper, Camera> implements CameraService {

    @Override
    public IPage<CameraVO> pageList(CameraListForm form) {
        LambdaQueryWrapper<Camera> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(form.getCameraName())) {
            qw.like(Camera::getName, form.getCameraName());
        }
        if (StringUtils.hasText(form.getLocation())) {
            qw.like(Camera::getLocation, form.getLocation());
        }
        if (form.getStatus() != null) {
            qw.eq(Camera::getStatus, form.getStatus());
        }
        qw.eq(Camera::getDeleted, 0);
        qw.orderByDesc(Camera::getCreateTime);
        Page<Camera> page = new Page<>(form.getPageNo(), form.getPageSize());
        IPage<Camera> cameraPage = this.page(page, qw);
        IPage<CameraVO> voPage = new Page<>(cameraPage.getCurrent(), cameraPage.getSize(), cameraPage.getTotal());
        List<CameraVO> voList = cameraPage.getRecords().stream().map(camera -> {
            CameraVO vo = new CameraVO();
            BeanUtils.copyProperties(camera, vo);
            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean switchStatus(Long id, Integer status) {
        Camera camera = new Camera();
        camera.setId(id);
        camera.setStatus(status);
        return this.updateById(camera);
    }
}
