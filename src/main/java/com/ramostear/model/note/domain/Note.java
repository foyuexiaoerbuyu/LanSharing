package com.ramostear.model.note.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @TableName note
 */
@Data
@TableName("note")
public class Note implements Serializable {
    /**
     *
     */
    private Integer id;

    /**
     *
     */
    private String userId;

    /**
     *
     */
    private String title;

    /**
     *
     */
    private String content;

    /**
     *
     */
    private Integer sort;

    /**
     * 0:临时 1：正式
     */
    private Integer type;

    private Date updateTime;
    private Date createTime;

    private Integer del_flag;

    /**
     * 0:活动 1:非活动
     */
    private Integer activityState;

//    private static final long serialVersionUID = 1L;

}