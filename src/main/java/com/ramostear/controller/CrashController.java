package com.ramostear.controller;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.file.FileNameUtil;
import com.ramostear.model.crash.base.PushLogUtilsStr;
import com.ramostear.model.crash.domain.Crash;
import com.ramostear.model.crash.service.CrashService;
import com.ramostear.util.AjaxResult;
import com.ramostear.util.DateUtil;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Date;

/**
 * 异常信息页面
 * url: http://192.168.110.222:8088/crash/saveContent
 * jsonBody: 日志内容
 * or
 * url: http://192.168.110.222:8088/crash/saveOrUpdate
 * jsonBody: {"content":"内容","title":"标题","userId":""}
 *
 * @author Mi
 */
@Api(tags = "异常信息")
@RestController
@RequestMapping("/crash")
public class CrashController {


    @Value("${file.upload.root.dir.crash-path}")
    String crashPath;

    @Autowired
    private CrashService crashService;


    @GetMapping("/index")
    public ModelAndView crash() {
        return new ModelAndView("crash");
    }

    @GetMapping("/wsLog")
    public ModelAndView crashWs() {
        return new ModelAndView("wsLog");
    }

    @GetMapping("/selList")
    @ResponseBody
    public AjaxResult selList() {
//        return crashService.list();
        return AjaxResult.success(crashService.selList(null));
    }

    @PostMapping("/saveOrUpdate")
    @ResponseBody
    public AjaxResult saveOrUpdate(@RequestBody Crash crash) {
        Date updateTime = new Date();
        crash.setUpdateTime(updateTime);
        crash.setTimeStr(DateUtil.formatDate(DateUtil.REGEX_DATE_TIME_1, updateTime));
        return AjaxResult.success(crashService.saveOrUpdate(crash));
    }

    @PostMapping("/saveContent")
    @ResponseBody
    public AjaxResult saveContent(@RequestBody String content) {
        Crash crash = new Crash();
        Date updateTime = new Date();
        crash.setContent(content);
        crash.setUpdateTime(updateTime);
        crash.setTimeStr(DateUtil.formatDate(DateUtil.REGEX_DATE_TIME_1, updateTime));
        return AjaxResult.success(crashService.saveOrUpdate(crash));
    }

    /**
     * 删除Crash
     */
    @GetMapping("/delCrash/{crashId}")
    @ResponseBody
    public AjaxResult delcrash(@PathVariable int crashId) {
        return crashService.delCrash(crashId);
    }

    /**
     * 查看指定id内容
     */
    @GetMapping("/getContentById/{crashId}")
    @ResponseBody
    public String getContent(@PathVariable int crashId) {
        return crashService.getById(crashId).getContent();
    }

    /**
     * Crash详情  没用着
     */
    @PostMapping("/detailCrash")
    @ResponseBody
    public Crash detailcrash(@RequestBody Crash crash) {
        return crashService.detailCrash(crash);
    }

    @PostMapping("/upload")
    public String uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            String fileName = file.getOriginalFilename();
            String filePath = crashPath + fileName;
            if (FileUtil.exist(filePath) && fileName != null) {
                filePath = filePath.replace(fileName, FileNameUtil.getPrefix(fileName) + DateUtil.formatCurrentDate(DateUtil.REGEX_DATE_TIME_1) + "." + FileNameUtil.getSuffix(fileName));
            }
            Path path = Paths.get(filePath);
            Files.write(path, file.getBytes());
            Crash crash = new Crash();
            crash.setType(1);
            crash.setContent(fileName);
            crash.setFilePath(filePath);
            Date updateTime = new Date();
            crash.setUpdateTime(updateTime);
            crash.setTimeStr(DateUtil.formatDate(DateUtil.REGEX_DATE_TIME_1, updateTime));
            crashService.addCrash(crash);
            return "上传文件成功";
        } catch (IOException e) {
            e.printStackTrace();
            return "上传文件失败:\n" + e.getLocalizedMessage();
        }
    }

//    @GetMapping("/download/{fileId}")
//    @ResponseBody
//    public ResponseEntity<Object> downloadFile(@PathVariable(name = "fileId") String fileId) throws FileNotFoundException {
//        try {
//            Crash crashFile = crashService.getById(fileId);
//            // 定义文件路径
//            Path filePath;
//            if (crashFile == null || !FileUtil.exist(crashFile.getFilePath())) {
//                filePath = Paths.get("src/main/resources/static/temp/" + fileId);
//            } else {
//                filePath = Paths.get(crashFile.getFilePath());
//            }
//            Resource resource = new ClassPathResource(filePath.toFile().getPath());
//
//            if (!Files.exists(filePath)) {
//                return ResponseEntity.notFound().build();
//            }
//
//            // 设置HTTP头
//            HttpHeaders headers = new HttpHeaders();
//            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filePath.getFileName() + "\"");
//            headers.add(HttpHeaders.CONTENT_TYPE, Files.probeContentType(filePath));
//
//            return new ResponseEntity<>(resource, headers, HttpStatus.OK);
//        } catch (IOException e) {
//            e.printStackTrace();
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
//        }
//    }


    @GetMapping("/download/{id}")
    @ResponseBody
    public ResponseEntity<Object> downloadFile(@PathVariable(name = "id") String id) throws IOException {
        // 假设这里有 crashService 的相关实现
        Crash crashFile = crashService.getById(id);
        File file;
        if (crashFile != null) {
            file = new File(crashFile.getFilePath());
        } else {
            if (FileUtil.exist(crashPath + id)) {
                file = new File(crashPath + id);
            } else {
                // 定义文件路径
                ClassPathResource resource = new ClassPathResource("static/temp/" + id);
                // 使用 InputStream 来读取资源内容
                InputStream inputStream = resource.getInputStream();
                // 这里假设 FileUtil 有一个方法可以将 InputStream 内容写入文件，你可能需要根据实际情况实现或调整该方法
                File copyFile = new File(crashPath + id);
                if (copyFile.exists()) {
                    copyFile.delete();
                }
                file = FileUtil.writeFromStream(inputStream, copyFile);
            }
        }
//        System.out.println("文件路径: " + file.getPath());
//        System.out.println("文件是否存在: " + !FileUtil.exist(file.getPath()));
        if (!FileUtil.exist(file.getPath())) {
            return ResponseEntity.notFound().build();
        }
        InputStreamResource resource = new InputStreamResource(new FileInputStream(file));

        HttpHeaders headers = new HttpHeaders();
        String fileName = file.getName();
        try {
            fileName = URLEncoder.encode(file.getName(), StandardCharsets.UTF_8.toString());
        } catch (UnsupportedEncodingException e) {
            // 这里可以考虑添加日志输出异常信息，而不是空操作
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

    private String PushLogUtils() {
        return PushLogUtilsStr.PushLogUtils;
    }

}
