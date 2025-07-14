package com.ramostear.model.media.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ramostear.model.media.domain.MediaFile;

import java.util.List;

/**
 * @author Administrator
 * @description 针对表【media_file】的数据库操作Service
 * @createDate 2024-09-09 20:32:57
 */
public interface MediaFileService extends IService<MediaFile> {

    void deleteBatchIds(List<Long> ids);

    MediaFile getByMd5(String md5);
}
