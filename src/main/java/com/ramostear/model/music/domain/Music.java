package com.ramostear.model.music.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @TableName music
 */
@Data
public class Music implements Serializable {
    private Long id;

    private String name;

    private String suffix;


    private Long tagId;

    private Integer delFlag;

    private Date createTime;

    private Date updateTime;

    private Integer sort;

    private String realPath;

    @TableField(exist = false)
    private String tagName;

    private String url;
    private String imgUrl;

    private static final long serialVersionUID = 1L;
}