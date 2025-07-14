package com.ramostear.model.music.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ramostear.model.music.domain.MusicTag;
import com.ramostear.model.music.mapper.MusicTagMapper;
import com.ramostear.model.music.service.MusicTagService;
import com.ramostear.util.AjaxResult;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @author Mi
 * @description 针对表【music_tag(小说表)】的数据库操作Service实现
 * @createDate 2024-05-12 12:44:41
 */
@Service
public class MusicTagServiceImpl extends ServiceImpl<MusicTagMapper, MusicTag>
        implements MusicTagService {

    @Override
    public AjaxResult addTag(String tagName) {
        MusicTag musicTag = new MusicTag();
        musicTag.setTagName(tagName);
        musicTag.setCreateTime(new Date());
        return save(musicTag) ? AjaxResult.success() : AjaxResult.error();
    }
}




