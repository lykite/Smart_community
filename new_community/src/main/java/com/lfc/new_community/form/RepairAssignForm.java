package com.lfc.new_community.form;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RepairAssignForm {

    @NotNull(message = "报修ID不能为空")
    private Long id;

    private Long handlerId;

    private String handlerName;

    private String handler;

    private String remark;
}
