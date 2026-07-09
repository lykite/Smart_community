package com.lfc.new_community.vo;

import lombok.Data;

import java.util.List;

@Data
public class PageVO<T> {

    private List<T> list;

    private Long total;
}
