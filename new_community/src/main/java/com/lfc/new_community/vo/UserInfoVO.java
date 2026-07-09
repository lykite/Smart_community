package com.lfc.new_community.vo;

import lombok.Data;

import java.util.List;

@Data
public class UserInfoVO {

    private Long userId;

    private String username;

    private String nickname;

    private String avatar;

    private List<String> roles;

    private List<MenuRouterVO> routers;
}
