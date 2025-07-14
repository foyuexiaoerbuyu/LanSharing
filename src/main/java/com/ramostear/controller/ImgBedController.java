package com.ramostear.controller;

import com.ramostear.model.img.service.impl.ImgBedServiceImpl;
import com.ramostear.util.AjaxResult;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import javax.websocket.server.PathParam;
import java.io.IOException;

/**
 * 图床
 * @author : ramostear
 * @date : 2019/3/8 0008-15:35
 */
@Api(tags = "图床")
@RestController
@RequestMapping("/imgBed")
public class ImgBedController {

    @Autowired
    ImgBedServiceImpl imgBedService;


    @GetMapping("/index")
    public ModelAndView ImgBed(Model model) {
//        imgBedService.getAllImg(model);
        return new ModelAndView("ImgBed");
    }

    /**单文件上传*/
    @PostMapping(value = "/uploadImg", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String fileUpload(@RequestParam("file") MultipartFile file) throws IOException {
        //return "redirect:/";
        return imgBedService.uploadFile(file);
    }

    /**多文件上传*/
    @PostMapping(value = "/uploadImgs", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String uploadImgs(@RequestParam("files") MultipartFile[] files) {
        return imgBedService.uploadFiles(files);
    }


    @GetMapping("/randomAcqImgUri")
    public String randomAcqImg() {
        return imgBedService.randomAcqImg();
    }

    @GetMapping("/delImg")
    public String delImg(@PathParam("fileName") String fileName) {
        imgBedService.delImg(fileName);
        return "删除成功";
    }
    @GetMapping("/getAllImg")
    public AjaxResult getAllImg() {
        return AjaxResult.success(imgBedService.getAllImg());
    }

//    @GetMapping("/download/{fileName}")
//    @ResponseBody
//    public ResponseEntity<Object> downloadFile(@PathVariable(name = "fileName") String fileName) throws FileNotFoundException {
//        File file = new File(fileUploadRootDir + fileName);
//        InputStreamResource resource = new InputStreamResource(new FileInputStream(file));
//
//        HttpHeaders headers = new HttpHeaders();
//        try {
//            fileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8.toString());
//        } catch (UnsupportedEncodingException e) {
//        }
//        headers.add("Content-Disposition", String.format("attachment;filename=\"%s", fileName));
//        headers.add("Cache-Control", "no-cache,no-store,must-revalidate");
//        headers.add("Pragma", "no-cache");
//        headers.add("Expires", "0");
//
//        ResponseEntity<Object> responseEntity = ResponseEntity.ok()
//                .headers(headers)
//                .contentLength(file.length())
//                .contentType(MediaType.parseMediaType("application/txt"))
//                .body(resource);
//        return responseEntity;
//    }

}
