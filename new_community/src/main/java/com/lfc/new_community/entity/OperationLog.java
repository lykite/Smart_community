package com.lfc.new_community.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("operation_log")
public class OperationLog implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    private String operation;

    private Integer type;

    private String ip;

    private String method;

    private String uri;

    @TableField("params")
    private String params;

    private Integer status;

    private Long cost;

    private LocalDateTime createTime;
}
