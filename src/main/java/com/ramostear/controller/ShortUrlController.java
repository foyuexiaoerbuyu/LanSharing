package com.ramostear.controller;

import com.ramostear.model.shorturl.service.ShortUrlService;
import com.ramostear.util.AjaxResult;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Map;

@Api(tags = "短链生成")
@RestController
@Slf4j
@RequestMapping("/shorturl")
public class ShortUrlController {
    @Resource
    private ShortUrlService shortUrlService;


    @GetMapping("/index")
    public ModelAndView index(HttpServletRequest request, HttpServletResponse response) {
        return new ModelAndView("ShortUrl");
    }

    @PostMapping("/generate")
    @ResponseBody
    public AjaxResult generateShortUrl(@RequestBody Map<String, String> requestBody) {
        // 保存到数据库的逻辑
        return shortUrlService.generateShortUrl(requestBody.get("originalUrl"));
    }

    @GetMapping("/getShortUrl/{shortCode}")
    @ResponseBody
    public AjaxResult getShortUrl(@PathVariable String shortCode) {
        return shortUrlService.getOriginalUrl(shortCode);
    }
}
