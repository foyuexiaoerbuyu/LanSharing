package com.ramostear.controller;

import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.io.*;

/**
 * http://192.168.1.9:8088/videos/index
 */
@RestController
@RequestMapping("/videos")
@Api(tags = "视频管理")
public class VideoController {

    @Value("${file.upload.root.dir.videos-path}")
    private String uploadDir;


    @GetMapping("/index")
    public ModelAndView index() {
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return new ModelAndView("videos");
    }

    @PostMapping("/upload")
    public ResponseEntity<String> handleFileUpload(@RequestParam("file") MultipartFile file) {
        try {
            File destinationFile = new File(uploadDir + File.separator + file.getOriginalFilename());
            file.transferTo(destinationFile);
            return ResponseEntity.ok("文件上传成功！");
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("文件上传失败！");
        }
    }

    @GetMapping("/videos/{filename}")
    public void getVideo(@PathVariable String filename, HttpServletResponse response) {
        File file = new File(uploadDir + File.separator + filename);
        if (file.exists()) {
            response.setContentType("video/mp4");
            try (InputStream inputStream = new FileInputStream(file);
                 OutputStream outputStream = response.getOutputStream()) {

                // 使用 Apache Commons IO 的 IOUtils.copy() 方法简化复制过程
                // StreamUtils.copy(inputStream, outputStream);  // 如果你在使用 Spring
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
                outputStream.flush(); // 刷新输出流

            } catch (IOException e) {
                e.printStackTrace();
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            }
        } else {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        }
    }

}
