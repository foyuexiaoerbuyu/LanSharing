package com.ramostear.controller;

import cn.hutool.crypto.digest.MD5;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ramostear.MyApplication;
import com.ramostear.model.sharefile.domain.ShareFile;
import com.ramostear.model.sharefile.mapper.ShareFileMapper;
import com.ramostear.model.sharefile.service.impl.ShareFileServiceImpl;
import com.ramostear.util.AjaxResult;
import com.ramostear.util.FileUtil;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.PostConstruct;
import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

/**
 * @说明 分享文件
 * @作者 Mi
 * @创建日期: 2024/1/156:59
 * @版本 1.0
 **/
@Api(tags = "分享文件")
@Controller
@RequestMapping("/shareFile")
public class ShareFileController {


    private static String fileUploadRootDir = null;

    @Value("${file.upload.root.dir.windows}")
    String fileUploadRootDirWindows;

    @Autowired
    ShareFileServiceImpl shareFileService;
    @Autowired
    ShareFileMapper shareFileMapper;

    @GetMapping("/index")
    public ModelAndView files(Model model) {
        LambdaQueryWrapper<ShareFile> query = new LambdaQueryWrapper<>();
        query.orderByDesc(ShareFile::getTime);
        List<ShareFile> shareFiles = shareFileMapper.selectList(query);
        model.addAttribute("data", shareFiles);
        return new ModelAndView("files");
    }


    /**
     * 延时初始化文件夹
     */
    @PostConstruct
    public void initFileRepository() {
        // 判断文件夹是否存在，不存在就创建
        System.out.println("延时初始化文件夹");
    }


    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseBody
    public String fileUpload(@RequestParam("file") MultipartFile file) throws IOException {
        if (file == null) {
            return "错误,检查文件";
        }

        Date updateTime = new Date();
        File convertFile = new File(fileUploadRootDirWindows + updateTime.getTime() + "." + FileUtil.getSuffix(file.getOriginalFilename()));
        if (convertFile.exists()) {
            return "文件已存在";
        }
        FileOutputStream fileOutputStream = new FileOutputStream(convertFile);
        fileOutputStream.write(file.getBytes());
        fileOutputStream.close();

        ShareFile entry = new ShareFile();
        entry.setFileName(file.getOriginalFilename());
        entry.setTime(updateTime);
        entry.setMd5(MD5.create().digestHex16(convertFile));
        entry.setPath(convertFile.getPath());
        entry.setUploadTime(updateTime);
        shareFileService.save(entry);

        return "文件上传成功";
    }

    @GetMapping("/stopService")
    @ResponseBody
    public AjaxResult stopService() {
        MyApplication.stopApplication();
        return AjaxResult.error("停止成功");
    }

    @GetMapping("/deleteFile/{id}")
    @ResponseBody
    public AjaxResult deleteFile(@PathVariable(name = "id") String id) throws FileNotFoundException {
        ShareFile shareFile = shareFileService.getById(id);
        shareFileService.removeById(id);
        File file = new File(shareFile.getPath());
        if (file.exists() && file.delete()) {
            return AjaxResult.success("删除成功");
        }
        return AjaxResult.error("删除失败");
    }

    @GetMapping("/download/{id}")
    @ResponseBody
    public ResponseEntity<Object> downloadFile(@PathVariable(name = "id") String id) throws FileNotFoundException {
        ShareFile shareFile = shareFileService.getById(id);
        File file = new File(shareFile.getPath());
        InputStreamResource resource = new InputStreamResource(new FileInputStream(file));

        HttpHeaders headers = new HttpHeaders();
        String fileName = shareFile.getFileName();
        try {
            fileName = URLEncoder.encode(shareFile.getFileName(), StandardCharsets.UTF_8.toString());
        } catch (UnsupportedEncodingException e) {
        }
        headers.add("Content-Disposition", String.format("attachment;filename=\"%s", fileName));
        headers.add("Cache-Control", "no-cache,no-store,must-revalidate");
        headers.add("Pragma", "no-cache");
        headers.add("Expires", "0");

        ResponseEntity<Object> responseEntity = ResponseEntity.ok()
                .headers(headers)
                .contentLength(file.length())
                .contentType(MediaType.parseMediaType("application/txt"))
                .body(resource);
        return responseEntity;
    }


}
