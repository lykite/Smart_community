package com.lfc.new_community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lfc.new_community.entity.InOutRecord;
import com.lfc.new_community.form.InOutListForm;
import com.lfc.new_community.mapper.InOutRecordMapper;
import com.lfc.new_community.service.InOutRecordService;
import com.lfc.new_community.vo.InOutRecordVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class InOutRecordServiceImpl extends ServiceImpl<InOutRecordMapper, InOutRecord> implements InOutRecordService {

    @Override
    public IPage<InOutRecordVO> pageList(InOutListForm form) {
        LambdaQueryWrapper<InOutRecord> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(form.getPersonName())) {
            qw.like(InOutRecord::getUserName, form.getPersonName());
        }
        if (StringUtils.hasText(form.getUserType())) {
            qw.eq(InOutRecord::getUserType, form.getUserType());
        }
        if (StringUtils.hasText(form.getPassType())) {
            qw.eq(InOutRecord::getPassType, form.getPassType());
        }
        if (StringUtils.hasText(form.getGateName())) {
            qw.like(InOutRecord::getDeviceName, form.getGateName());
        }
        if (StringUtils.hasText(form.getDirection())) {
            qw.eq(InOutRecord::getDirection, form.getDirection());
        }
        if (StringUtils.hasText(form.getStatus())) {
            qw.eq(InOutRecord::getStatus, form.getStatus());
        }
        if (form.getStartTime() != null) {
            qw.ge(InOutRecord::getPassTime, form.getStartTime());
        }
        if (form.getEndTime() != null) {
            qw.le(InOutRecord::getPassTime, form.getEndTime());
        }
        qw.orderByDesc(InOutRecord::getPassTime);
        Page<InOutRecord> page = new Page<>(form.getPageNo(), form.getPageSize());
        IPage<InOutRecord> recordPage = this.page(page, qw);
        IPage<InOutRecordVO> voPage = new Page<>(recordPage.getCurrent(), recordPage.getSize(), recordPage.getTotal());
        List<InOutRecordVO> voList = recordPage.getRecords().stream().map(record -> {
            InOutRecordVO vo = new InOutRecordVO();
            BeanUtils.copyProperties(record, vo);
            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public List<InOutRecordVO> latestRecords(int limit) {
        LambdaQueryWrapper<InOutRecord> qw = new LambdaQueryWrapper<>();
        qw.orderByDesc(InOutRecord::getPassTime);
        qw.last("LIMIT " + limit);
        return this.list(qw).stream().map(record -> {
            InOutRecordVO vo = new InOutRecordVO();
            BeanUtils.copyProperties(record, vo);
            return vo;
        }).collect(Collectors.toList());
    }
}
