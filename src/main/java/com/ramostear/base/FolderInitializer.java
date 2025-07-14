package com.ramostear.base;

import com.ramostear.util.FileUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class FolderInitializer implements ApplicationRunner {


    @Value("${file.upload.root.dir.windows}")
    String uploadPath;
    @Value("${file.upload.root.dir.fiction-path}")
    String fictionPath;
    @Value("${file.upload.root.dir.cache-path}")
    String cachePath;
    @Value("${file.upload.root.dir.crash-path}")
    String crashPath;
    @Value("${file.upload.root.dir.share-path}")
    String sharePath;
    @Value("${file.upload.root.dir.log-path}")
    String logPath;
    @Value("${file.upload.root.dir.img-bed-path}")
    String imgBedPath;
    @Value("${file.upload.root.dir.zhihu-path}")
    String zhiHuPath;
    @Value("${file.upload.root.dir.musics-path}")
    String musicsPath;


    @Override
    public void run(ApplicationArguments args) throws Exception {
        System.out.println("开始初始化文件夹");
        FileUtil.createDir(uploadPath);
        FileUtil.createDir(fictionPath);
        FileUtil.createDir(cachePath);
        FileUtil.createDir(crashPath);
        FileUtil.createDir(sharePath);
        FileUtil.createDir(logPath);
        FileUtil.createDir(imgBedPath);
        FileUtil.createDir(zhiHuPath);
        FileUtil.createDir(musicsPath);

//        String osName = System.getProperty("os.name");
//        if (osName.startsWith("Mac OS")) {
//            // 苹果
//            fileUploadRootDir = fileUploadRootDirMac;
//        } else if (osName.startsWith("Windows")) {
//            // windows
//            fileUploadRootDir = fileUploadRootDirWindows;
//        } else {
//            // unix or linux
//            fileUploadRootDir = fileUploadRootDirLinux;
//        }
//        Resource fileResource = new ClassPathResource("static/temp/WebSocketClientUtils.java");
//        return ResponseEntity.ok()
//                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileResource.getFilename())
//                .body(fileResource);
    }
}
