package com.ramostear.controller;

import com.ramostear.comm.FileCategory;
import com.ramostear.comm.KeyValBen;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/api/files")
public class FileUploadController {


    @GetMapping
    public ModelAndView index() {
        return new ModelAndView("uploadFiles");
    }

    @GetMapping("/getCategory")
    @ResponseBody
    public List<KeyValBen> getFileCategories() {
        FileCategory[] categories = FileCategory.values();

        List<KeyValBen> keyValBens = new ArrayList<>();
        for (FileCategory category : categories) {
            keyValBens.add(new KeyValBen(category.getName(), category));
        }

        return keyValBens;
    }


    @PostMapping("/upload")
    public ResponseEntity<String> handleFileUpload(
            @RequestParam("files") MultipartFile[] files,
            @RequestParam("fileCategory") FileCategory fileCategory) throws IOException {

        List<String> fileNames = Arrays.stream(files)
                .map(MultipartFile::getOriginalFilename)
                .collect(Collectors.toList());

        String category = fileCategory.getName();

//        for (MultipartFile file : files) {
//            // 1. 检查文件MD5，避免重复上传
//            String md5 = MD5.create().digestHex16(file.getInputStream());
//            FileEntity existingFile = fileService.findByMd5(md5);
//
//            if (existingFile == null) {
//                // 文件不存在，进行保存操作
//                String filePath = "/path/to/save/files/" + file.getOriginalFilename();
//                File dest = new File(filePath);
//                file.transferTo(dest);
//
//                // 2. 保存文件信息到数据库
//                FileEntity fileEntity = new FileEntity();
//                fileEntity.setFileName(file.getOriginalFilename());
//                fileEntity.setFilePath(filePath);
//                fileEntity.setCategory(category);
//                fileEntity.setMd5(md5);
//                fileService.save(fileEntity); // 保存文件信息到数据库
//            } else {
//                // 文件已存在，可以做相应处理，如返回文件已存在的信息
//            }
//        }

        return ResponseEntity.status(HttpStatus.OK).body("Files uploaded successfully: " + fileNames + ", Category: " + category);
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long id) {
        // 3. 根据文件ID下载文件
//        FileEntity fileEntity = fileService.findById(id);
//
//        if (fileEntity != null) {
//            Resource resource = new FileSystemResource(new File(fileEntity.getFilePath()));
//            return ResponseEntity.ok()
//                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileEntity.getFileName() + "\"")
//                    .body(resource);
//        } else {
        return ResponseEntity.notFound().build();
//        }
    }
}
