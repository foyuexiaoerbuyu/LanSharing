package com.ramostear.model.shorturl.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * @TableName short_url
 */
@Data
@TableName("short_url")
public class ShortUrl implements Serializable {
    private Integer id;

    private String originalUrl;

    private String shortUrl;

    private static final long serialVersionUID = 1L;
}