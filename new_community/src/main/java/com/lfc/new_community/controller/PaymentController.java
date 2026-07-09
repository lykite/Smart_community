package com.lfc.new_community.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.lfc.new_community.annotation.LogAnnotation;
import com.lfc.new_community.util.Result;
import com.lfc.new_community.entity.Payment;
import com.lfc.new_community.form.PaymentListForm;
import com.lfc.new_community.form.PaymentPayForm;
import com.lfc.new_community.service.PaymentService;
import com.lfc.new_community.vo.PageVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "物业管理-缴费管理")
@RestController
@RequestMapping
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Operation(summary = "缴费列表查询")
    @GetMapping("/payment/list")
    public Result<PageVO<Payment>> list(@ModelAttribute PaymentListForm form) {
        IPage<Payment> page = paymentService.pageList(form);
        PageVO<Payment> pageVO = new PageVO<>();
        pageVO.setList(page.getRecords());
        pageVO.setTotal(page.getTotal());
        return Result.success(pageVO);
    }

    @Operation(summary = "缴费详情")
    @GetMapping("/payment/{id}")
    public Result<Payment> detail(@PathVariable Long id) {
        return Result.success(paymentService.getById(id));
    }

    @Operation(summary = "新增缴费记录")
    @LogAnnotation(value = "新增缴费记录", type = 2)
    @PostMapping("/payment/add")
    public Result<Void> add(@RequestBody Payment payment) {
        paymentService.save(payment);
        return Result.success();
    }

    @Operation(summary = "编辑缴费记录")
    @LogAnnotation(value = "编辑缴费记录", type = 3)
    @PutMapping("/payment/update")
    public Result<Void> update(@RequestBody Payment payment) {
        paymentService.updateById(payment);
        return Result.success();
    }

    @Operation(summary = "删除缴费记录")
    @LogAnnotation(value = "删除缴费记录", type = 4)
    @DeleteMapping("/payment/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        paymentService.removeById(id);
        return Result.success();
    }

    @Operation(summary = "缴费支付")
    @LogAnnotation(value = "缴费支付", type = 3)
    @PutMapping("/payment/pay")
    public Result<Void> pay(@RequestBody @Valid PaymentPayForm form) {
        paymentService.pay(form);
        return Result.success();
    }

    @Operation(summary = "手动标记逾期")
    @PostMapping("/payment/mark-overdue")
    public Result<Void> markOverdue() {
        paymentService.markOverdueDaily();
        return Result.success();
    }

    @Operation(summary = "缴费导出")
    @GetMapping("/payment/export")
    public Result<String> export() {
        return Result.success("导出");
    }
}
