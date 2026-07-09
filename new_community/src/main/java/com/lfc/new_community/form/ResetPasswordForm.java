package com.lfc.new_community.form;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ResetPasswordForm {

    @NotNull(message = "用户ID不能为空")
    private Long id;

    private String newPassword;
}
