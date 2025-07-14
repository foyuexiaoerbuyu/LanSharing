package com.ramostear.controller;

import com.ramostear.util.AjaxResult;
import io.swagger.annotations.Api;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

/**剪切板相关  两个接口发送和获取*/
@Api(tags = "剪切板相关")
@Controller
@RequestMapping("/clipboard")
public class ClipboardController {

    private String content;

    @PostMapping("/send")
    @ResponseBody
    public AjaxResult add(@RequestBody String content) {
        this.content = content;
        return AjaxResult.success();
    }

    @GetMapping("/get")
    @ResponseBody
    public AjaxResult detailNote() {
        return AjaxResult.success(content);
    }


    @GetMapping("/crash")
    public String crash() {
        return "crash";
    }

}
