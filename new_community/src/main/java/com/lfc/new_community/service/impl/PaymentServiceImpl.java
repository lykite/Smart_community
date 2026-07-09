package com.lfc.new_community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lfc.new_community.entity.Payment;
import com.lfc.new_community.form.PaymentListForm;
import com.lfc.new_community.form.PaymentPayForm;
import com.lfc.new_community.mapper.PaymentMapper;
import com.lfc.new_community.service.PaymentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class PaymentServiceImpl extends ServiceImpl<PaymentMapper, Payment> implements PaymentService {

    @Override
    public IPage<Payment> pageList(PaymentListForm form) {
        LambdaQueryWrapper<Payment> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(form.getHouseNo())) {
            qw.like(Payment::getBuildingInfo, form.getHouseNo());
        }
        if (StringUtils.hasText(form.getOwnerName())) {
            qw.like(Payment::getOwnerName, form.getOwnerName());
        }
        if (StringUtils.hasText(form.getStatus())) {
            qw.eq(Payment::getStatus, form.getStatus());
        }
        if (StringUtils.hasText(form.getType())) {
            qw.eq(Payment::getType, form.getType());
        }
        qw.orderByDesc(Payment::getCreateTime);
        Page<Payment> page = new Page<>(form.getPageNo(), form.getPageSize());
        return this.page(page, qw);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean pay(PaymentPayForm form) {
        Payment payment = this.getById(form.getId());
        if (payment == null) {
            throw new IllegalArgumentException("缴费记录不存在");
        }
        payment.setStatus("已缴费");
        payment.setPayTime(LocalDateTime.now());
        payment.setPayMethod(form.getPayMethod());
        return this.updateById(payment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markOverdueDaily() {
        QueryWrapper<Payment> qw = new QueryWrapper<>();
        qw.eq("status", "未缴费").lt("deadline", LocalDate.now());
        this.list(qw).forEach(p -> {
            p.setStatus("逾期");
            this.updateById(p);
        });
    }
}
