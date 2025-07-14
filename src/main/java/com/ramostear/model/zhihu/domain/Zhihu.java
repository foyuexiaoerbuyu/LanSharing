package com.ramostear.model.zhihu.domain;

import lombok.Data;

import java.io.Serializable;

/**
 * @TableName zhihu
 */
@Data
public class Zhihu implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer id;
    /*标签:分类用 比如:实用 精选 社会 历史人物 */
    private String tag;
    private String title;
    private String fileName;
    private String content;
    //0:文本 1:图片 2:其他
    private Integer type;
    /*原始链接*/
    private String primitiveLink;
    /*真实路径*/
    private String realPath;
}