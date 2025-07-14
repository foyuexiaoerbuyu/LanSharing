package com.ramostear.model.crash.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 *
 * @TableName crash
 */
@Data
@TableName("crash")
public class Crash implements Serializable {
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

    private Date updateTime;

    private String timeStr;

    private int del_flag;
    /**0:文本 1:文件*/
    private Integer type;
    /**文件路径*/
    private String filePath;

//    private static final long serialVersionUID = 1L;

}