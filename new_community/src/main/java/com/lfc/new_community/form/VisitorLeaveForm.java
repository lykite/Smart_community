package com.lfc.new_community.form;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class VisitorLeaveForm {

    @NotNull(message = "访客记录ID不能为空")
    private Long id;
}
