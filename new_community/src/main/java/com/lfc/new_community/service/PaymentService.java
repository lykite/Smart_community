package com.lfc.new_community.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lfc.new_community.entity.Payment;
import com.lfc.new_community.form.PaymentListForm;
import com.lfc.new_community.form.PaymentPayForm;

public interface PaymentService extends IService<Payment> {

    IPage<Payment> pageList(PaymentListForm form);

    boolean pay(PaymentPayForm form);

    void markOverdueDaily();
}
