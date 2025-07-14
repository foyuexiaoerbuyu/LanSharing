package com.ramostear.model.music.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ramostear.model.music.domain.MusicTag;
import com.ramostear.util.AjaxResult;

/**
 * @author Mi
 * @description 针对表【music_tag(小说表)】的数据库操作Service
 * @createDate 2024-05-12 12:44:41
 */
public interface MusicTagService extends IService<MusicTag> {

    AjaxResult addTag(String tagName);
}
