package com.lfc.new_community.vo;

import com.lfc.new_community.entity.User;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class UserVO extends User {

    private String role;

    private String roleName;

    private List<String> roles;

    private List<Long> roleIds;
}
