package com.ramostear.model.media.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ramostear.model.media.domain.MediaFile;
import com.ramostear.model.media.mapper.MediaFileMapper;
import com.ramostear.model.media.service.MediaFileService;
import com.ramostear.util.FileUtil;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author Administrator
 * @description 针对表【media_file】的数据库操作Service实现
 * @createDate 2024-09-09 20:32:57
 */
@Service
public class MediaFileServiceImpl extends ServiceImpl<MediaFileMapper, MediaFile>
        implements MediaFileService {


    /**
     * 递归删除所有相关记录
     *
     * @param ids 要删除的ID列表
     */
    public void deleteByIdsWithChildren(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }

        for (Long id : ids) {
            // 查找所有以当前id为parentId的记录
            List<MediaFile> children = baseMapper.selectList(new LambdaQueryWrapper<MediaFile>().eq(MediaFile::getParentId, id));

            // 如果有子记录，递归删除子记录
            if (children != null && !children.isEmpty()) {
                List<Long> childIds = children.stream().map(MediaFile::getId).collect(Collectors.toList());
                deleteByIdsWithChildren(childIds);
            }

            MediaFile mediaFile = getById(id);
            if (mediaFile != null && mediaFile.getPath() != null) {
                FileUtil.deleteFile(mediaFile.getPath());
            }
            // 删除当前记录
            removeById(id);
        }
    }

    @Override
    public void deleteBatchIds(List<Long> ids) {
        deleteByIdsWithChildren(ids);
    }

    @Override
    public MediaFile getByMd5(String md5) {
        return getOne(new LambdaQueryWrapper<MediaFile>().eq(MediaFile::getMd5, md5));
    }
}




