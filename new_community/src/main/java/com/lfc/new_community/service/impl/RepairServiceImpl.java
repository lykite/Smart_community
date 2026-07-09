package com.lfc.new_community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lfc.new_community.configuration.FileUploadConfig;
import com.lfc.new_community.entity.Repair;
import com.lfc.new_community.form.RepairAddForm;
import com.lfc.new_community.form.RepairAssignForm;
import com.lfc.new_community.form.RepairFinishForm;
import com.lfc.new_community.form.RepairListForm;
import com.lfc.new_community.mapper.RepairMapper;
import com.lfc.new_community.service.RepairService;
import com.lfc.new_community.vo.RepairVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class RepairServiceImpl extends ServiceImpl<RepairMapper, Repair> implements RepairService {

    @Autowired
    private FileUploadConfig fileUploadConfig;

    @Override
    public IPage<RepairVO> pageList(RepairListForm form) {
        LambdaQueryWrapper<Repair> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(form.getTitle())) {
            qw.like(Repair::getTitle, form.getTitle());
        }
        if (StringUtils.hasText(form.getReporterName())) {
            qw.like(Repair::getApplicantName, form.getReporterName());
        }
        if (StringUtils.hasText(form.getStatus())) {
            qw.eq(Repair::getStatus, form.getStatus());
        }
        if (StringUtils.hasText(form.getType())) {
            qw.eq(Repair::getType, form.getType());
        }
        qw.orderByDesc(Repair::getCreateTime);
        Page<Repair> page = new Page<>(form.getPageNo(), form.getPageSize());
        IPage<Repair> repairPage = this.page(page, qw);
        IPage<RepairVO> voPage = new Page<>(repairPage.getCurrent(), repairPage.getSize(), repairPage.getTotal());
        List<RepairVO> voList = repairPage.getRecords().stream().map(repair -> {
            RepairVO vo = new RepairVO();
            BeanUtils.copyProperties(repair, vo);
            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assign(RepairAssignForm form) {
        Repair repair = this.getById(form.getId());
        if (repair == null) {
            throw new IllegalArgumentException("报修单不存在");
        }
        Long handlerId = form.getHandlerId();
        String handlerName = form.getHandlerName();
        if (!StringUtils.hasText(handlerName) && StringUtils.hasText(form.getHandler())) {
            handlerName = form.getHandler();
        }
        if (handlerId == null && StringUtils.hasText(handlerName)) {
            try {
                handlerId = (long) Math.abs(handlerName.hashCode() % 10000) + 1;
            } catch (Exception ignored) {}
        }
        repair.setHandlerId(handlerId);
        repair.setHandlerName(handlerName);
        repair.setStatus("处理中");
        repair.setAssignTime(LocalDateTime.now());
        if (StringUtils.hasText(form.getRemark())) {
            repair.setRemark(form.getRemark());
        }
        return this.updateById(repair);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean finish(RepairFinishForm form) {
        Repair repair = this.getById(form.getId());
        if (repair == null) {
            throw new IllegalArgumentException("报修单不存在");
        }
        repair.setStatus("已完成");
        repair.setFinishTime(LocalDateTime.now());
        repair.setRemark(form.getRemark());
        return this.updateById(repair);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createWithImages(RepairAddForm form) {
        Repair repair = new Repair();
        BeanUtils.copyProperties(form, repair);
        repair.setStatus("待处理");
        repair.setCreateTime(LocalDateTime.now());
        MultipartFile[] images = form.getImages();
        if (images != null && images.length > 0) {
            List<String> urls = new ArrayList<>();
            String repairDir = fileUploadConfig.getRepairDir();
            File dir = new File(repairDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            for (MultipartFile img : images) {
                if (!img.isEmpty()) {
                    String originalName = img.getOriginalFilename();
                    String ext = originalName != null && originalName.contains(".")
                            ? originalName.substring(originalName.lastIndexOf(".")) : ".jpg";
                    String fileName = UUID.randomUUID().toString().replace("-", "") + ext;
                    File dest = new File(dir, fileName);
                    try {
                        img.transferTo(dest);
                        urls.add("/upload/repair/" + fileName);
                    } catch (Exception e) {
                        throw new RuntimeException("文件上传失败", e);
                    }
                }
            }
            if (!urls.isEmpty()) {
                repair.setImages(String.join(",", urls));
            }
        }
        return this.save(repair);
    }
}
