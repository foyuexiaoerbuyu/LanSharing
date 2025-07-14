package com.ramostear.model.tmpnotepad.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 临时记事本
 *
 * @TableName tmp_notepad
 */
@TableName(value = "tmp_notepad")
@Data
public class TmpNotepad implements Serializable {
    /**
     * 主键
     */
    @TableId
    @TableField("page_number")
    private String pageNumber;

    /**
     * 内容
     */
    private String content;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 0:存在 1:删除
     */
    private Integer delFlag;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}