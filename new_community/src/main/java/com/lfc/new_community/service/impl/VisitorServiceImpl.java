package com.lfc.new_community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lfc.new_community.entity.Visitor;
import com.lfc.new_community.form.VisitorAddForm;
import com.lfc.new_community.form.VisitorListForm;
import com.lfc.new_community.mapper.VisitorMapper;
import com.lfc.new_community.service.VisitorService;
import com.lfc.new_community.util.RandomUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
public class VisitorServiceImpl extends ServiceImpl<VisitorMapper, Visitor> implements VisitorService {

    @Override
    public IPage<Visitor> pageList(VisitorListForm form) {
        LambdaQueryWrapper<Visitor> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(form.getVisitorName())) {
            qw.like(Visitor::getVisitorName, form.getVisitorName());
        }
        if (StringUtils.hasText(form.getPhone())) {
            qw.like(Visitor::getVisitorPhone, form.getPhone());
        }
        if (StringUtils.hasText(form.getVisitCode())) {
            qw.eq(Visitor::getVisitCode, form.getVisitCode());
        }
        if (StringUtils.hasText(form.getStatus())) {
            qw.eq(Visitor::getStatus, form.getStatus());
        }
        qw.orderByDesc(Visitor::getVisitTime);
        Page<Visitor> page = new Page<>(form.getPageNo(), form.getPageSize());
        return this.page(page, qw);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Visitor register(VisitorAddForm form) {
        Visitor visitor = new Visitor();
        BeanUtils.copyProperties(form, visitor);
        String visitCode = RandomUtil.randomNumbers(8);
        visitor.setVisitCode(visitCode);
        visitor.setTempQr(visitCode);
        visitor.setVisitTime(LocalDateTime.now());
        visitor.setStatus("访问中");
        this.save(visitor);
        return visitor;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean leave(Long id) {
        Visitor visitor = this.getById(id);
        if (visitor == null) {
            throw new IllegalArgumentException("访客记录不存在");
        }
        visitor.setStatus("已离开");
        visitor.setLeaveTime(LocalDateTime.now());
        return this.updateById(visitor);
    }

    @Override
    public Visitor getByCode(String code) {
        LambdaQueryWrapper<Visitor> qw = new LambdaQueryWrapper<>();
        qw.eq(Visitor::getVisitCode, code);
        return this.getOne(qw);
    }
}
