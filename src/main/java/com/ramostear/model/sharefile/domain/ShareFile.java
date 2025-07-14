package com.ramostear.model.sharefile.domain;



import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @TableName share_file
 */
@Data
public class ShareFile implements Serializable {
    private Integer id;

    private String fileName;

    private String md5;

    private Date time;

    private String path;
    private Date uploadTime;

    private static final long serialVersionUID = 1L;
}