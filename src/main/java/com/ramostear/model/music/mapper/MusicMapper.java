package com.ramostear.model.music.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ramostear.model.music.domain.Music;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author Mi
 * @description 针对表【music(小说表)】的数据库操作Mapper
 * @createDate 2024-05-12 12:05:58
 * @Entity com.ramostear.model.music.domain.Music
 */
public interface MusicMapper extends BaseMapper<Music> {

    @Select("SELECT\n" +
            "        music.id,\n" +
            "        music.name,\n" +
            "        music_tag.tag_name,\n" +
            "        music.suffix,\n" +
            "        music.create_time,\n" +
            "        music.tag_id,\n" +
            "        music.del_flag,\n" +
            "        music.update_time,\n" +
            "        music.sort,\n" +
            "        music.real_path,\n" +
            "        music.url\n" +
            "FROM\n" +
            "        music\n" +
            "LEFT JOIN\n" +
            "        music_tag ON music.tag_id = music_tag.id\n" +
            "WHERE\n" +
            "        1=1\n" +
            "        AND (music_tag.tag_name = #{tagName} OR COALESCE(#{tagName}, '') = '')\n" +
            "ORDER BY\n" +
            "        music_tag.id DESC")
    List<Music> selListByTag1(@Param("tagName") String tagName);

    List<Music> selectMusics();

    //作用方法同上
//    List<Music> selListByTag(@Param("tagName") String tagName);

}
