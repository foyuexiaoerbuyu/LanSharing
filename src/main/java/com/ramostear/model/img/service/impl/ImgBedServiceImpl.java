package com.ramostear.model.img.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ramostear.model.img.domain.ImgBed;
import com.ramostear.model.img.mapper.ImgBedMapper;
import com.ramostear.model.img.service.ImgBedService;
import com.ramostear.util.FileUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/**
 * @author Mi
 * @description 针对表【img_bed】的数据库操作Service实现
 * @createDate 2024-01-14 08:41:55
 */
@Service
public class ImgBedServiceImpl extends ServiceImpl<ImgBedMapper, ImgBed>
        implements ImgBedService {

    @Value("${file.upload.root.dir.img-bed-prefix}")
    String imgBedPrefix;
    @Value("${file.upload.root.dir.img-bed-path}")
    String imgBedPath;
    @Value("${server.port}")
    String serverPort;


    @Autowired
    private HttpServletRequest request;

    /**随机获取一张图片*/
    public String randomAcqImg() {
        FileUtil.createDir(imgBedPath);
        try {
            File folder = new File(imgBedPath);  // 替换为你的文件夹路径
            File[] listOfFiles = folder.listFiles();  // 获取文件夹下所有文件

            if (listOfFiles != null && listOfFiles.length > 0) {  // 如果文件夹非空，且至少含有一个文件
                int fileIndex = new Random().nextInt(listOfFiles.length);  // 生成随机数
                File randomFile = listOfFiles[fileIndex];  // 获取一个随机文件
                return request.getServerName() + ":" + serverPort + imgBedPrefix + randomFile.getName();
            } else {
                return "Folder is empty or doesn't exist";
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

//    /**
//     * 获取全部图片
//     */
//    public List<String> getAllImg() {
//        FileUtil.createDirectories(imgBedPath);
//        File file = new File(imgBedPath);
//        if (!file.exists()) {
//            return new ArrayList<>();
//        }
//        String finalIp = SpringbootUtils.getIP() + ":" + serverPort + imgBedPrefix;
//        return Arrays.stream(file.list()).map(fileName -> finalIp + fileName).collect(Collectors.toList());
//    }

    public List<ImgBed> getAllImg() {
        List<ImgBed> imgs = new ArrayList<>();
        File file = new File(imgBedPath);
        if (!file.exists()) {
            return imgs;
        }
        String finalIp = "http://" + request.getServerName() + ":" + request.getServerPort() + imgBedPrefix;
        String[] list = file.list();
        for (int i = 0; i < list.length; i++) {
            ImgBed image = new ImgBed();
            image.setId(i);
            image.setName(list[i]);
            image.setUrl(finalIp + list[i]);
            imgs.add(image);
        }
        return imgs;
    }


    public void delImg(String fileName) {
        cn.hutool.core.io.FileUtil.del(imgBedPath + fileName);
    }

    public String uploadFile(MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename();
//        String pathName = imgBedPath + originalFilename;

        //把原始文件名用分割开
        String[] split = originalFilename.split(" \\.");
        //获取扩展名
        String extendName = split[split.length - 1];
        System.out.println(extendName);
        String fileName = UUID.randomUUID().toString() + "." + extendName;
        String filePath = imgBedPath + fileName;
        file.transferTo(new File(filePath));

        String ipAddress = request.getHeader("X-Forwarded-For");
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("Proxy-Client-IP");
        }
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getRemoteAddr();
        }

        String host = request.getServerName();
        int port = request.getServerPort();
        System.out.println("Host: " + host + ", Port: " + port + "  " + imgBedPrefix + fileName + "   " + ipAddress);
        return "http://" + ipAddress + ":" + serverPort + imgBedPrefix + fileName;
    }

    /**多文件上传*/
    public String uploadFiles(MultipartFile[] files) {
        String host = request.getServerName();
        int port = request.getServerPort();
        System.out.println("Host: " + host + ", Port: " + port + "  " + imgBedPrefix + "   ");
        if (files != null && files.length > 0) {
            StringBuilder sb = new StringBuilder();
//            List<ImgBed> list = new ArrayList<>();
            String urlPrefix = "http://" + host + ":" + port + imgBedPrefix;
            for (MultipartFile file : files) {
                FileUtil.writeFile(imgBedPath, file);
                if (sb.length() > 1) sb.append("\n");
                sb.append(urlPrefix + file.getOriginalFilename());
                // 处理每个上传的文件，可以保存到服务器或进行其他操作
                System.out.println("Received file: " + file.getOriginalFilename());
//                list.add(new ImgBed(file.getOriginalFilename(), imgBedPath + file.getOriginalFilename(), urlPrefix + file.getOriginalFilename()));
            }
//            this.saveOrUpdateBatch(list);
            return sb.toString();
        } else {
            return "No files were uploaded";
        }
    }
}
