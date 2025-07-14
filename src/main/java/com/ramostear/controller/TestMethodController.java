package com.ramostear.controller;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.ramostear.MyApplication;
import com.ramostear.model.note.domain.TestMethod;
import com.ramostear.util.AjaxResult;
import com.ramostear.util.FileUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 *@说明 测试接口方法 http://localhost:8088/testMethod
 *@作者 Mi
 *@创建日期: 2024/1/156:15
 *@版本 1.0
 **/
@Api(tags = "测试接口")
@Controller
@RequestMapping("/testMethod")
public class TestMethodController {


    @Value("${file.upload.root.dir.cache-path}")
    String cachePath;
    private final String testMethodFilePath = "testMethod.txt";

    @GetMapping
    public String testMethod() {
        return "testMethod";
    }

    /*测试数据*/
    @GetMapping("/testData")
    public String testData() {
        return "testData";
    }

    @GetMapping("/test")
    @ResponseBody
    public AjaxResult stopService() {

        return AjaxResult.success("这是一个测试方法 测试get方法");
    }

    @GetMapping("/getContent")
    @ResponseBody
    public AjaxResult getContent() {
        try {
            File file = new File(cachePath + testMethodFilePath);
            if (!file.exists()) {
                file.createNewFile();
            }
            return AjaxResult.success("加载成功", FileUtil.readFile(cachePath + testMethodFilePath));
        } catch (IOException e) {
            e.printStackTrace();
            return AjaxResult.error("加载失败: " + e.getMessage());
        }
    }

    @PostMapping("/saveContent")
    @ResponseBody
    public AjaxResult saveContent(@RequestBody Map<String, String> requestBody) {
        String content = requestBody.get("content");
        try {
            FileUtil.writeFile(cachePath + testMethodFilePath, content);
            return AjaxResult.success("保存成功", content);
        } catch (IOException e) {
            e.printStackTrace();
            return AjaxResult.error("保存失败: " + e.getMessage());
        }
    }

    /**测试接口专用 测试新数据*/
    @GetMapping("/getTestJson")
    @ResponseBody
    public String getTestJson(@RequestParam("jsonKey") String jsonKey) {
        try {
            File file = new File(cachePath + testMethodFilePath);
            if (!file.exists()) {
                file.createNewFile();
            }
            JSONArray jsonArray = JSONUtil.parseArray(FileUtil.readFile(cachePath + testMethodFilePath));
            for (int i = 0; i < jsonArray.size(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                if (jsonObject.getStr("key").equals(jsonKey)) {
                    return jsonObject.getStr("value");
                }
            }
            return null;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 测试接口专用 测试新数据  json字符串提交
     */
    @ApiOperation("测试方法kv保存 json提交")
    @PostMapping("/postTestJsonStr")
    @ResponseBody
    public String postTestJsonStr(@RequestBody TestMethod testMethod) {
        try {
            File file = new File(cachePath + testMethodFilePath);
            if (!file.exists()) {
                file.createNewFile();
            }
            String fileData = FileUtil.readFile(cachePath + testMethodFilePath);
            JSONArray jsonArray = JSONUtil.parseArray(fileData);
            for (int i = 0; i < jsonArray.size(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                if (jsonObject.getStr("key").equals(testMethod.getJsonKey())) {
                    jsonObject.set("value", testMethod.getJsonValue());
                    jsonObject.set("type", 0);
                    FileUtil.writeFile(cachePath + testMethodFilePath, jsonArray.toString());
                    return "修改成功";
                }
            }
            return "添加成功";
        } catch (IOException e) {
            e.printStackTrace();
            return "添加失败";
        }
    }

    /**
     * 优先使用 postTestJsonStr 方法
     * 测试接口专用 测试新数据 表单提交
     * @param jsonKey 第一个输入框的内容,也就是key
     * @param jsonValue 第二个输入框的内容,也就是Vale
     */
    @ApiOperation("测试方法kv保存 from提交")
    @PostMapping("/postTestJson")
    @ResponseBody
    @Deprecated
    public String postTestJson(@RequestParam("jsonKey") String jsonKey, @RequestParam("jsonValue") String jsonValue) {
        try {
            File file = new File(cachePath + testMethodFilePath);
            if (!file.exists()) {
                file.createNewFile();
            }
            JSONArray jsonArray = JSONUtil.parseArray(FileUtil.readFile(cachePath + testMethodFilePath));
            for (int i = 0; i < jsonArray.size(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                if (jsonObject.getStr("key").equals(jsonKey)) {
                    jsonObject.set("value", jsonValue);
                    jsonObject.set("type", 0);
                    FileUtil.writeFile(cachePath + testMethodFilePath, jsonArray.toString());
                    return "修改成功";
                }
            }
            return "添加成功";
        } catch (IOException e) {
            e.printStackTrace();
            return "添加失败";
        }
    }

    /**测试接口专用 测试新数据*/
    @GetMapping("/delTestJson")
    @ResponseBody
    public AjaxResult delTestJson(@RequestParam("jsonKey") String jsonKey) {
        try {
            File file = new File(cachePath + testMethodFilePath);
            if (!file.exists()) {
                file.createNewFile();
            }
            JSONArray jsonArray = JSONUtil.parseArray(FileUtil.readFile(cachePath + testMethodFilePath));
            for (int i = 0; i < jsonArray.size(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                if (jsonObject.getStr("key").equals(jsonKey)) {
                    jsonArray.remove(jsonObject);
                    File keyFile = new File(cachePath + jsonObject.getStr("key"));
                    if (keyFile.exists()) {
                        FileUtils.delete(keyFile);
                    }
                    break;
                }
            }
            FileUtil.writeFile(cachePath + testMethodFilePath, jsonArray.toString());
            return AjaxResult.error("删除成功");
        } catch (IOException e) {
            e.printStackTrace();
            return AjaxResult.error("加载失败: " + e.getMessage());
        }
    }

    @PostMapping("/upload")
    @ResponseBody
    public String handleFileUpload(@RequestParam("file") MultipartFile file) {
        // /testMethod/download/cmfa.apk   file.getOriginalFilename()
        try {
            File convertFile = new File(cachePath + file.getOriginalFilename());
            if (convertFile.exists()) {
                return "文件已存在";
            }
            FileOutputStream fileOutputStream = new FileOutputStream(convertFile);
            fileOutputStream.write(file.getBytes());
            fileOutputStream.close();

            JSONArray jsonArray = JSONUtil.parseArray(FileUtil.readFile(cachePath + testMethodFilePath));
            JSONObject jo = new JSONObject();
            //file.getOriginalFilename(), "/testMethod/download/" + file.getOriginalFilename()
            jo.set("key", file.getOriginalFilename());
            jo.set("value", "/testMethod/download/" + file.getOriginalFilename());
            jo.set("type", 1);
            jsonArray.add(jo);
            FileUtil.writeFile(cachePath + testMethodFilePath, jsonArray.toString());
        } catch (IOException e) {
            return "上传失败";
        }
        return "上传成功";
    }

    @GetMapping("/download/{fileName}")
    @ResponseBody
    public ResponseEntity<Object> downloadFile(@PathVariable(name = "fileName") String fileName) throws FileNotFoundException {
        File file = new File(cachePath + fileName);
        InputStreamResource resource = new InputStreamResource(new FileInputStream(file));

        HttpHeaders headers = new HttpHeaders();
        try {
            fileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8.toString());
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
