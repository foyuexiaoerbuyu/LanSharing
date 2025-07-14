package com.ramostear.model.user.domain;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @TableName user
 */
@Data
public class User implements Serializable {
    private Long id;

    private String name;

    private String pwd;

    private Date createDate;

    private Date updateDate;

    private static final long serialVersionUID = 1L;
}