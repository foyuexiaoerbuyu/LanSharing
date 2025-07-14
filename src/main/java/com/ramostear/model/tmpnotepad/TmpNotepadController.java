package com.ramostear.model.tmpnotepad;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ramostear.model.tmpnotepad.domain.TmpNotepad;
import com.ramostear.model.tmpnotepad.service.impl.TmpNotepadServiceImpl;
import com.ramostear.util.AjaxResult;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Date;
import java.util.Map;

/**
 * @说明 临时记事本 http://localhost:8088/tmpNotepad?pageNumber=khc4Zu
 * @作者 Mi
 * @创建日期: 2024/1/156:15
 * @版本 1.0
 **/
@Api(tags = "记事本")
@RestController
@RequestMapping("/tmpNotepad")
public class TmpNotepadController {

    @Autowired
    private TmpNotepadServiceImpl tmpNotepadService;

    @GetMapping("/index")
    public ModelAndView noteBook(Model model) {
        return new ModelAndView("tmpNotepad");
    }

    @GetMapping("/getTmpNotepadContent")
    @ResponseBody
    public AjaxResult getTmpNotepadContent(@RequestParam("pageNumber") String pageNumber) {
        TmpNotepad tmpNotepad = tmpNotepadService.getOne(new LambdaQueryWrapper<TmpNotepad>().eq(TmpNotepad::getPageNumber, pageNumber));
        if (tmpNotepad == null) {
            tmpNotepad = new TmpNotepad();
            tmpNotepad.setPageNumber(pageNumber);
            tmpNotepad.setCreateTime(new Date());
            tmpNotepadService.save(tmpNotepad);
        }
        return AjaxResult.success(tmpNotepad);
    }

    @PostMapping("/saveTmpNotepad")
    @ResponseBody
    public AjaxResult saveTmpNotepad(@RequestParam("pageNumber") String pageNumber, @RequestBody Map<String, String> requestBody) {
        TmpNotepad tmpNotepad = new TmpNotepad();
        tmpNotepad.setPageNumber(pageNumber);
        tmpNotepad.setContent(requestBody.get("content"));
        return tmpNotepadService.saveOrUpdate(tmpNotepad) ? AjaxResult.success("保存成功", tmpNotepad) : AjaxResult.error("保存失败");
    }

    @PostMapping("/autosaveTmpNotepad")
    @ResponseBody
    public AjaxResult autosaveTmpNotepad(@RequestParam("pageNumber") String pageNumber, @RequestBody Map<String, String> requestBody) {
        TmpNotepad tmpNotepad = new TmpNotepad();
        tmpNotepad.setPageNumber(pageNumber);
        tmpNotepad.setContent(requestBody.get("content"));
        return tmpNotepadService.saveOrUpdate(tmpNotepad) ? AjaxResult.success("保存成功", tmpNotepad.getContent()) : AjaxResult.error("保存失败");
    }
}
