package com.ramostear.model.qrcode;

import com.ramostear.util.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Map;

@RestController
@RequestMapping("/api/qrcode")
public class QrcodeController {

    @Autowired
    private QrcodeService qrcodeService;


    @RequestMapping("/index")
    public ModelAndView index() {
        return new ModelAndView("qrcode");
    }

    @PostMapping("/generate")
    public AjaxResult generateQrcode(@RequestBody Map<String, String> request) {
        String content = request.get("content");
        String imageUrl = qrcodeService.generateQrcode(content);
        return AjaxResult.success(new QrcodeItem(content, imageUrl));
    }
    @GetMapping("/clearQrCodeImgs")
    public AjaxResult clearQrCodeImgs() {
        return AjaxResult.success("已删除:"+qrcodeService.clearQrCodeImgs()+"个文件");
    }
}    