package com.ramostear.model.fiction.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * @TableName fiction_chapter_content
 */
@Data
@TableName("fiction_chapter_content")
public class FictionChapterContent implements Serializable {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String title;

    private String content;

    private Long fictionId;

    private Integer sort;

    private static final long serialVersionUID = 1L;
}