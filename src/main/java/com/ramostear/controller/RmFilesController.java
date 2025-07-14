package com.ramostear.controller;

import com.ramostear.util.FileUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * 管理远端文件
 */
@Controller
@Slf4j
@RequestMapping("/RmFiles")
public class RmFilesController {

    @Value("${file.RmFiles.root.dir}")
    private String rmFilesRootDir;


    @GetMapping
    @ResponseBody
    public List<FileInfo> listFiles(@RequestParam(defaultValue = ".") String path) {
        if (path.equals(".")) {
            path = rmFilesRootDir;
        }
        File folder = new File(path);
        File[] files = folder.listFiles();
        List<FileInfo> fileInfos = new ArrayList<>();

        if (files != null) {
            for (File file : files) {
                fileInfos.add(new FileInfo(file.getName(), file.isDirectory(), file.getAbsolutePath()));
            }
        }

        return fileInfos;
    }

    @GetMapping("/open")
    public String openFile1() {
        return "RmFiles";
    }

//    @GetMapping("/open")
//    public RedirectView openFile(@RequestParam String path) {
//        return new RedirectView("file:///" + path);
//    }

//    @GetMapping("/media/{filename}")
//    public ResponseEntity<Resource> getMedia(@PathVariable String filename) throws IOException {
//        Resource resource = new ClassPathResource(baseDir+"/tttt.mp4");
//        if (!resource.exists()) {
//            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
//        }
//
//        HttpHeaders headers = new HttpHeaders();
//        headers.add(HttpHeaders.CONTENT_TYPE, "application/octet-stream");
//
//        return new ResponseEntity<>(resource, headers, HttpStatus.OK);
//    }

    @GetMapping("/media")
    @ResponseBody
    public ResponseEntity<Resource> getMedia(@RequestParam String path) throws IOException {
        String decodedPath = URLDecoder.decode(path, StandardCharsets.UTF_8.name());
        decodedPath = decodedPath.replace("\\.\\", "\\");
        log.info("decodedPath:{} {}", decodedPath, path);
//        Path videoPath = Paths.get("videos/" + filename);
//        Path videoPath = Paths.get(baseDir+"/tttt.mp4");
        try {
//            String filePath = basePath + parentPath + File.separator + fileName; // 确保路径正确
            String filePath = rmFilesRootDir + "/tttt.mp4";
            File file = new File(filePath);

            if (!file.exists()) {
                return ResponseEntity.notFound().build(); // 文件不存在时返回 404
            }

            Resource resource = new FileSystemResource(file); // 创建 FileSystemResource

            // 根据文件类型设置 Content-Type
            MediaType mediaType;
            String contentType = FileUtil.getContentType(filePath);
            if (contentType != null) {
                mediaType = MediaType.parseMediaType(contentType);
            } else {
                mediaType = MediaType.APPLICATION_OCTET_STREAM; // 默认类型
            }

            return ResponseEntity.ok()
                    .contentType(mediaType) // 设置 Content-Type
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 处理其他异常
        }
    }

//    @GetMapping("/file/view")
//    public ResponseEntity<Resource> viewFile(@RequestParam String fileName, @RequestParam String parentPath) {
//        try {
//            String filePath = basePath + parentPath + File.separator + fileName; // 确保路径正确
//            File file = new File(filePath);
//
//            if (!file.exists()) {
//                return ResponseEntity.notFound().build(); // 文件不存在时返回 404
//            }
//
//            Resource resource = new FileSystemResource(file); // 创建 FileSystemResource
//
//            // 根据文件类型设置 Content-Type
//            MediaType mediaType;
//            String contentType = FileUtil.getContentType(fileName);
//            if (contentType != null) {
//                mediaType = MediaType.parseMediaType(contentType);
//            } else {
//                mediaType = MediaType.APPLICATION_OCTET_STREAM; // 默认类型
//            }
//
//            return ResponseEntity.ok()
//                    .contentType(mediaType) // 设置 Content-Type
//                    .body(resource);
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 处理其他异常
//        }
//    }

    @GetMapping("/download/{filename}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String filename) throws IOException {
        Resource resource = new ClassPathResource("static/files/" + filename);
        if (!resource.exists()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"");
        headers.add(HttpHeaders.CONTENT_TYPE, "application/octet-stream");

        return new ResponseEntity<>(resource, headers, HttpStatus.OK);
    }

    public static class FileInfo {
        private String name;
        private boolean isDirectory;
        private String path;

        public FileInfo(String name, boolean isDirectory, String path) {
            this.name = name;
            this.isDirectory = isDirectory;
            this.path = path;
        }

        public String getName() {
            return name;
        }

        public boolean isDirectory() {
            return isDirectory;
        }

        public String getPath() {
            return path;
        }
    }
}