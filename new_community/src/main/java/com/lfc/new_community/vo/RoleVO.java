package com.lfc.new_community.vo;

import com.lfc.new_community.entity.Role;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class RoleVO extends Role {

    private List<Long> menuIds;
}
