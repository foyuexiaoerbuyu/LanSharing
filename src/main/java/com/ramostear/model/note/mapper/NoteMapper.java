package com.ramostear.model.note.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ramostear.model.note.domain.Note;
import org.apache.ibatis.annotations.Mapper;


/**
* @author Mi
* @description 针对表【note】的数据库操作Mapper
* @createDate 2023-12-29 22:30:05
* @Entity com.ramostear.model.note.domain.Note
*/
@Mapper
public interface NoteMapper extends BaseMapper<Note> {

}
