package com.ramostear.model.music.domain;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @TableName music_tag
 */
@Data
public class MusicTag implements Serializable {
    private Long id;

    private String tagName;

    private Date createTime;

    private Date updateTime;

    private Integer sort;

    private static final long serialVersionUID = 1L;
}