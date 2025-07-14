package com.ramostear.model.media.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @TableName media_file
 */
@Data
public class MediaFile implements Serializable {
    /**
     *
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     *
     */
    private String name;

    /**
     *
     */
    private String path;
    /**
     *
     */
    private String url;

    /**
     *
     */
    private String type;

    private String md5;

    /**
     *
     */
    @Deprecated
    private Long directoryId;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long parentId;
    private Boolean isDir;

    /**
     * 更新时间
     * https://cloud.tencent.com/developer/article/2396937
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)   //插入和更新时填充字段
    private Date updateTime;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)   //插入和更新时填充字段
    private Date createTime;

    private static final long serialVersionUID = 1L;

}