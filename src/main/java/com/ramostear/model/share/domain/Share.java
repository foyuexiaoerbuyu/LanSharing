package com.ramostear.model.share.domain;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 *
 * @TableName share
 */
@Data
@ApiModel("分享/收藏")
public class Share implements Serializable {
    /**
     *
     */
    @ApiModelProperty(value = "主键id")
    private Integer id;

    /**
     *
     */
    @ApiModelProperty(value = "内容")
    private String content;

    /**
     *
     */
    @ApiModelProperty(value = "图片连接")
    private String url;
    /**
     *
     */
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;
    /**
     *
     */
    @ApiModelProperty(value = "删除时间")
    private Date delTime;

    @ApiModelProperty(value = "删除标识 0:存在 1:删除")
    private int delFlag;



    private static final long serialVersionUID = 1L;


}