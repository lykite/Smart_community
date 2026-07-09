package com.lfc.new_community.form;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SwitchStatusForm {

    @NotNull(message = "ID不能为空")
    private Long id;

    @NotNull(message = "状态不能为空")
    private Integer status;
}
