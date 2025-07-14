package com.ramostear.model.media.domain;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @TableName media_file
 */
@Data
public class MediaFileVo implements Serializable {
    /**
     *
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long parentId;
    private List<MediaFile> children;

    /**
     *
     */
    private String name;
//
//    /**
//     *
//     */
//    private String path;
//    /**
//     *
//     */
//    private String realPath;
//
//    /**
//     *
//     */
//    private String type;
//
//    /**
//     *
//     */
//    @Deprecated
//    private Long directoryId;
//    private Boolean isDir;


}