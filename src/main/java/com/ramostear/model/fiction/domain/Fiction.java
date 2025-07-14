package com.ramostear.model.fiction.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @TableName Fiction
 */
@Data
@TableName("fiction")
public class Fiction implements Serializable {
    /**
     *
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

//    /**
//     *注释不存在字段
//     */
//    @TableField(exist = false)
//    private String fictionId;

    /**
     *
     */
    private String bookName;

    /**
     * 文件大小 新加  原来没有
     */
    private String fileLength;

    /**
     * 0:短篇 1长篇
     */
    private int type;
    /**
     * 分类
     */
    private String categories;
    private Integer categoriesId;
    private boolean isCollect;

//    /**
//     *分类名称(表不存在的字段 不存在的字段 不存在字段)
//     */
//    @TableField(exist = false)
//    private String name;

    /**
     * 最后阅读章节id
     */
    private Long lastRead;
//
//    /**
//     *
//     */
//    private Integer sort;

    private Date updateTime;

    private int del_flag;
    private String realPath;

    private String md5;

//    private static final long serialVersionUID = 1L;

}
