package com.lfc.new_community.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class PaymentPayForm {

    @NotNull(message = "缴费ID不能为空")
    private Long id;

    private String payMethod;

    private BigDecimal paidAmount;

    private String remark;
}
