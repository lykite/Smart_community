package com.lfc.new_community.form;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class RoleUpdateForm {

    @NotNull(message = "角色ID不能为空")
    private Long id;

    private String name;

    private String code;

    private String description;

    private Integer status;

    private List<Long> menuIds;
}
