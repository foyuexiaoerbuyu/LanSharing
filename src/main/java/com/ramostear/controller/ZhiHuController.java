package com.ramostear.controller;

import com.google.gson.Gson;
import com.ramostear.model.zhihu.domain.Zhihu;
import com.ramostear.model.zhihu.service.ZhihuService;
import com.ramostear.util.AjaxResult;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Api(tags = "知乎")
@RestController
@RequestMapping("/zhiHu")
public class ZhiHuController {

    @Autowired
    private ZhihuService zhihuService;

    @RequestMapping("/index")
    public ModelAndView zhihu() {
        return new ModelAndView("zhihu");
    }

    /**
     * 随机获取十条数据
     */
    @GetMapping("/selectRandom/{num}")
    @ResponseBody
    public  AjaxResult selectRandom(@PathVariable int num) {
        if (num == 0 || num > 100) {
            num = 10;
        }
        List<Zhihu> zhihus = zhihuService.selectRandom(num);
        for (Zhihu zhihu : zhihus) {
            zhihu.setContent(zhihu.getContent()
                    .replace("<img ", "<img align=\"left\" width=\"320\" hspace=\"5\" vspace=\"5\" ")
                    .replace("<p class=\"ztext-empty-paragraph\"><br></p>", "")
            );
        }
        System.out.println(new Gson().toJson(zhihus));
        return AjaxResult.success(zhihus);
    }


    @PostMapping("/crawling")
    @ResponseBody
    public AjaxResult crawling(@RequestParam(value = "url") String url, @RequestParam(value = "tag") String tag) {
        return zhihuService.crawling(url, tag);
    }

//    @GetMapping("/selList/{userId}")
//    @ResponseBody
//    public List<Note> selList(@PathVariable String userId) {
//        return noteService.selList(userId);
//    }
//
//    /**
//     * 没用着
//     */
//    @PostMapping("/updateNote")
//    @ResponseBody
//    @Deprecated
//    public AjaxResult updateNote(@RequestBody Note note) {
//        return noteService.updateNote(note);
//    }
//
//    @PostMapping("/saveOrUpdate")
//    @ResponseBody
//    public AjaxResult saveOrUpdate(@RequestBody Note note) {
//        note.setUpdateTime(System.currentTimeMillis());
//        return AjaxResult.success(noteService.saveOrUpdate(note));
//    }
//
//    /**
//     * 删除便签
//     */
//    @GetMapping("/delNote/{noteId}")
//    @ResponseBody
//    public AjaxResult delNote(@PathVariable int noteId) {
//        return noteService.delNote(noteId);
//    }
//
//    /**
//     * 便签详情
//     */
//    @PostMapping("/detailNote")
//    @ResponseBody
//    public Note detailNote(@RequestBody Note note) {
//        return noteService.detailNote(note);
//    }

}
