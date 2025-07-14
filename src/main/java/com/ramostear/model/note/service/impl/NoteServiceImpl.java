package com.ramostear.model.note.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ramostear.base.Constant;
import com.ramostear.model.note.domain.Note;
import com.ramostear.model.note.mapper.NoteMapper;
import com.ramostear.model.note.service.NoteService;
import com.ramostear.util.AjaxResult;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * @author Mi
 * @description 针对表【note】的数据库操作Service实现
 * @createDate 2023-12-29 22:30:05
 */
@Service
public class NoteServiceImpl extends ServiceImpl<NoteMapper, Note>
        implements NoteService {

    @Resource
    private NoteMapper noteMapper;

    @Override
    public List<Note> pageList(int userId) {
        return null;
    }

    @Override
    public List<Note> selList(String userId) {
        LambdaQueryWrapper<Note> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Note::getUserId, userId).orderByDesc(Note::getUpdateTime)
                .eq(Note::getDel_flag, Constant.DEL_FLAG_UN_DELETE);
        return noteMapper.selectList(queryWrapper);
    }

    @Override
    public AjaxResult addNote(Note note) {
        if (note.getCreateTime() == null) {
            note.setCreateTime(new Date());
        }
        if (note.getUpdateTime() == null) {
            note.setUpdateTime(new Date());
        }
        return this.save(note) ? AjaxResult.success("保存成功") : AjaxResult.error("保存失败");
    }

    @Override
    public AjaxResult updateNote(Note note) {
        return this.save(note) ? AjaxResult.success("更新成功") : AjaxResult.error("更新失败");
    }

    @Override
    public Note detailNote(Note note) {
        LambdaQueryWrapper<Note> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Note::getId, note.getId()).eq(Note::getUserId, note.getUserId())
                .eq(Note::getDel_flag, Constant.DEL_FLAG_UN_DELETE);
        return noteMapper.selectOne(queryWrapper);
    }

    @Override
    public AjaxResult delNote(Integer id) {
        LambdaUpdateWrapper<Note> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Note::getId, id);
        updateWrapper.set(Note::getUpdateTime, new Date());
        updateWrapper.set(Note::getDel_flag, Constant.DEL_FLAG_DELETE);
        return noteMapper.update(updateWrapper) > 0 ? AjaxResult.success("删除成功") : AjaxResult.error("删除失败");
    }

    @Override
    public Boolean unDelNote() {
        LambdaQueryWrapper<Note> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Note::getUpdateTime).eq(Note::getDel_flag, Constant.DEL_FLAG_DELETE).last("LIMIT 1");
        Note latestEntity = noteMapper.selectOne(queryWrapper);
        if (latestEntity == null) {
            return false;
        }
        LambdaUpdateWrapper<Note> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Note::getId, latestEntity.getId()).set(Note::getDel_flag, Constant.DEL_FLAG_UN_DELETE);
        return noteMapper.update(updateWrapper) > 0;
    }

}
