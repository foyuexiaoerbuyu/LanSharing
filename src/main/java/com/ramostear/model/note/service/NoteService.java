package com.ramostear.model.note.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ramostear.model.note.domain.Note;
import com.ramostear.util.AjaxResult;

import java.util.List;

/**
 * @author Mi
 * @description 针对表【note】的数据库操作Service
 * @createDate 2023-12-29 22:30:05
 */
public interface NoteService extends IService<Note> {
    List<Note> pageList(int userId);

    List<Note> selList(String userId);

    AjaxResult addNote(Note note);

    AjaxResult updateNote(Note note);

    Note detailNote(Note id);

    AjaxResult delNote(Integer id);

    /**
     * 撤销删除
     */
    Boolean unDelNote();

}
