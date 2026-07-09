package com.lfc.new_community.form;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RepairFinishForm {

    @NotNull(message = "报修ID不能为空")
    private Long id;

    private String remark;
}
