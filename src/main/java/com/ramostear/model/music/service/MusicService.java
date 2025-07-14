package com.ramostear.model.music.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ramostear.model.music.domain.Music;
import com.ramostear.model.music.domain.dto.SearchMusicDTO;
import com.ramostear.util.AjaxResult;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @author Mi
 * @description 针对表【music(小说表)】的数据库操作Service
 * @createDate 2024-05-12 12:05:58
 */
public interface MusicService extends IService<Music> {

    AjaxResult uploadMusicFile(MultipartFile[] files, String tagName, Long tagId);

    List<Music> selListByTag(String tag);

    /**
     * 查询所有音乐并根据标签进行移动分类
     */
    AjaxResult startClassify();

    List<Music> searchMusics(SearchMusicDTO musicName);
}
