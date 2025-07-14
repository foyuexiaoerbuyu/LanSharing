package com.ramostear.model.fiction.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ramostear.model.fiction.domain.FictionChapter;
import com.ramostear.model.fiction.service.FictionChapterService;
import com.ramostear.model.fiction.mapper.FictionChapterMapper;
import org.springframework.stereotype.Service;

/**
* @author Mi
* @description 针对表【fiction_chapter(小说章节表)】的数据库操作Service实现
* @createDate 2024-03-03 16:39:32
*/
@Service
public class FictionChapterServiceImpl extends ServiceImpl<FictionChapterMapper, FictionChapter>
implements FictionChapterService{

}
