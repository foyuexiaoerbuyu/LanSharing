package com.ramostear.model.fiction.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ramostear.model.fiction.domain.FictionChapterContent;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;


/**
 * @author Mi
 * @description 针对表【fiction_chapter_content(小说章节内容表)】的数据库操作Mapper
 * @createDate 2024-03-03 16:39:54
 * @Entity com.ramostear.model.fiction.domain.FictionChapterContent
 */
public interface FictionChapterContentMapper extends BaseMapper<FictionChapterContent> {

    /*sql注解查询*/
    @Select("SELECT id, title FROM fiction_chapter_content WHERE fiction_id = #{fictionId} ORDER BY id ")
    List<Map<String, Object>> selectIdAndTitleByFictionId(Long fictionId);

    /*查询最后阅读的3章内容*/
    @Select("SELECT * FROM fiction_chapter_content WHERE fiction_id = #{fictionId} AND (id > #{lastRead} OR #{lastRead} IS NULL) ORDER BY id  LIMIT 1 ")
    List<FictionChapterContent> selListLimit3(@Param("fictionId") Long fictionId, @Param("lastRead") Long lastRead);
}
