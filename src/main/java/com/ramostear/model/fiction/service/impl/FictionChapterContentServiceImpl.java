package com.ramostear.model.fiction.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ramostear.model.fiction.domain.FictionChapterContent;
import com.ramostear.model.fiction.service.FictionChapterContentService;
import com.ramostear.model.fiction.mapper.FictionChapterContentMapper;
import org.springframework.stereotype.Service;

/**
* @author Mi
* @description 针对表【fiction_chapter_content(小说章节内容表)】的数据库操作Service实现
* @createDate 2024-03-03 16:39:54
*/
@Service
public class FictionChapterContentServiceImpl extends ServiceImpl<FictionChapterContentMapper, FictionChapterContent>
implements FictionChapterContentService{

}
