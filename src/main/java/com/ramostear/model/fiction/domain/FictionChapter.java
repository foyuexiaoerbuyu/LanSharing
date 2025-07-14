package com.ramostear.model.fiction.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * @TableName fiction_chapter
 */
@Data
@TableName("fiction_chapter")
public class FictionChapter implements Serializable {
    private Long id;

    private Long fictionId;

    private String title;

    private static final long serialVersionUID = 1L;
}