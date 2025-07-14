package com.ramostear.controller;

import cn.hutool.core.io.FileUtil;
import com.ramostear.model.img.domain.ImgBed;
import com.ramostear.model.websocket.WebSocketServer;
import com.ramostear.util.AjaxResult;
import com.ramostear.util.StringUtil;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

@Api(tags = "WebSocket")
@Controller
@RequestMapping("/socket")
public class WebSocketController {

    @Value("${file.upload.root.dir.crash-path}")
    String crashPath;

    /**
     * 连接开发服务端的websocket
     */
    @GetMapping
    public ModelAndView websocket() {
        return new ModelAndView("websocket");
    }

    /**
     * 连接项目集成的websocket
     * 页面请求: http://172.16.28.77:8088/socket/index/100
     */
    @GetMapping("/index/{userId}")
    public ModelAndView socket(@PathVariable(required = false) String userId) {
        ModelAndView mav = new ModelAndView("/socket1");
        mav.addObject("userId", StringUtil.defVal(userId, "admin"));
        ImgBed imgBed = new ImgBed();
        return mav;
    }

    /**
     * 推送数据接口: http://172.16.28.77:8088/socket/push/100/%E4%BD%A0%E5%A5%BD%E5%95%8A
     */
    @ResponseBody
    @GetMapping("/push/{cid}/{message}")
    public AjaxResult pushToWeb(@PathVariable String cid, @PathVariable String message) {
        Map<String, Object> result = new HashMap<>();
        try {
            WebSocketServer.sendInfo(message, cid);
            result.put("userId", cid);
            result.put("sendMsg", message);
            return AjaxResult.success(result);
        } catch (IOException e) {
            e.printStackTrace();
            return AjaxResult.error("推送失败: " + e.getLocalizedMessage());
        }
    }

    @GetMapping("/download/{id}")
    @ResponseBody
    public ResponseEntity<Object> downloadFile(@PathVariable(name = "id") String id) throws IOException {

        File file = null;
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

        InputStreamResource resource = new InputStreamResource(new FileInputStream(file));

        HttpHeaders headers = new HttpHeaders();

        headers.add("Content-Disposition", String.format("attachment;filename=\"%s", file.getName()));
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
