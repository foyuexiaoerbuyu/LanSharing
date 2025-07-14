package com.ramostear.model.img.domain;

import java.io.Serializable;
import lombok.Data;

/**
 * @TableName img_bed
 */
@Data
public class ImgBed implements Serializable {
    private Integer id;

    private String url;

    private String path;

    private String md5;

    private String name;

    public ImgBed() {
    }
    public ImgBed(String name, String path,String url) {
        this.url = url;
        this.path = path;
        this.name = name;
    }

    private static final long serialVersionUID = 1L;
}