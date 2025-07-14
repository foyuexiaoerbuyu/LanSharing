package com.ramostear.controller;

import com.ramostear.model.note.domain.Note;
import com.ramostear.model.note.service.NoteService;
import com.ramostear.util.AjaxResult;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Arrays;
import java.util.Date;

@Api(tags = "便签")
@RestController
@RequestMapping("/note")
public class NoteController {

    @Autowired
    private NoteService noteService;

    @GetMapping("/index")
    public ModelAndView note() {
        return new ModelAndView("note");
    }

    /**
     * 没用着
     */
    @GetMapping("/pageList/{userId}")
    @ResponseBody
    @Deprecated
    public AjaxResult pageList(@PathVariable int userId) {
        return AjaxResult.success(noteService.pageList(userId));
    }

    @GetMapping("/selList/{userId}")
    @ResponseBody
    public AjaxResult selList(@PathVariable String userId) {
        return AjaxResult.success(noteService.selList(userId));
    }

    /**
     * 没用着
     */
    @PostMapping("/add")
    @ResponseBody
    @Deprecated
    public AjaxResult add(@RequestBody Note note) {
        return noteService.addNote(note);
    }

    /**
     * 没用着
     */
    @PostMapping("/updateNote")
    @ResponseBody
    @Deprecated
    public AjaxResult updateNote(@RequestBody Note note) {
        return noteService.updateNote(note);
    }

    @PostMapping("/saveOrUpdate")
    @ResponseBody
    public AjaxResult saveOrUpdate(@RequestBody Note note) {
        // 设置更新时间为当前时间
        Date currDate = new Date();
        note.setUpdateTime(currDate);
        if (note.getId() == null) {
            note.setCreateTime(currDate);
        }

        // 如果标题是"新建便签"，则更新标题为内容中的第一个非空行
        if ("新建便签".equals(note.getTitle())) {
            String firstNonEmptyLine = Arrays.stream(note.getContent().split("\n"))
                    .map(String::trim)
                    .filter(line -> !line.isEmpty())
                    .findFirst()
                    .orElse(""); // 如果没有非空行，则设置为空字符串

            note.setTitle(firstNonEmptyLine);
        }
        return noteService.saveOrUpdate(note) ? AjaxResult.success(note) : AjaxResult.error();
    }

    /**
     * 删除便签
     */
    @GetMapping("/delNote/{noteId}")
    @ResponseBody
    public AjaxResult delNote(@PathVariable int noteId) {
        return noteService.delNote(noteId);
    }

    /**
     * 撤销删除
     */
    @GetMapping("/unDelNote/{pwd}")
    @ResponseBody
    public AjaxResult unDelNote(@PathVariable String pwd) {
//        if (!pwd.equals("123456")) {
//            return AjaxResult.error("密码错误");
//        }
        return noteService.unDelNote() ? AjaxResult.success() : AjaxResult.error();
    }

    /**
     * 便签详情
     */
    @PostMapping("/detailNote")
    @ResponseBody
    public Note detailNote(@RequestBody Note note) {
        return noteService.detailNote(note);
    }

}
