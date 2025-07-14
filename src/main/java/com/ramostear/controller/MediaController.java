package com.ramostear.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ramostear.model.media.domain.MediaFile;
import com.ramostear.model.media.domain.MediaFileVo;
import com.ramostear.model.media.service.MediaFileService;
import com.ramostear.util.AjaxResult;
import com.ramostear.util.CommUtils;
import com.ramostear.util.FileUtil;
import com.ramostear.util.VideoToImageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.MalformedURLException;
import java.net.URLEncoder;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Collections;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/media")
public class MediaController {
    @Value("${file.upload.root.dir.media-path}")
    String mediaPath;

//    @Autowired
//    private MediaDirectoryService mediaDirectoryService;

    @Autowired
    private MediaFileService mediaFileService;

    @RequestMapping("/index")
    public ModelAndView index() {
        LambdaQueryWrapper<MediaFile> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MediaFile::getParentId, null);
        queryWrapper.eq(MediaFile::getDirectoryId, null);
        List<MediaFile> list = mediaFileService.list(queryWrapper);
        if (!list.isEmpty()) {

        }
        return new ModelAndView("mediaIndex");
    }

    @RequestMapping("/directory")
    public ModelAndView mediaDirectory(@RequestParam(required = false) Long parentId) {
        System.out.println("parentId = " + parentId);
        return new ModelAndView("mediaDirectory");
    }


    @GetMapping("/init")
    public AjaxResult init() {
//        String initPath = mediaPath + "/init/";
//        File initDir = new File(initPath);
//        try {
//            if (initDir.exists() && initDir.isDirectory()) {
//                File[] files = initDir.listFiles();
//                if (files != null) {
//                    for (File file : files) {
//                        if (file.isDirectory()) {
//                            initializeDirectory(file, null);
//                        } else {
//                            initializeFile(file, null);
//                        }
//                    }
//                }
//            }
//        } catch (IOException e) {
//            return AjaxResult.error(e.getMessage());
//        }
        return AjaxResult.warn("接口还没做");
    }

//    private void initializeDirectory(File dir, Long parentId) throws IOException {
//        // Move directory to C:\work\media\
//        File newDir = new File(mediaPath + dir.getName());
//        if (!newDir.exists()) {
//            Files.move(dir.toPath(), newDir.toPath());
//        }
//
//        MediaFile mediaFile = new MediaFile();
//        mediaFile.setName(newDir.getName());
//        mediaFile.setParentId(parentId);
//        mediaFile.setIsDir(newDir.isDirectory());
//        Date createTime = new Date();
//        mediaFile.setCreateTime(createTime);
//        mediaFile.setUpdateTime(createTime);
//        mediaFileService.save(mediaFile);
//
//        Long currentDirId = mediaFile.getId();
//
//        File[] files = newDir.listFiles();
//        if (files != null) {
//            for (File file : files) {
//                if (file.isDirectory()) {
//                    initializeDirectory(file, currentDirId);
//                } else {
//                    initializeFile(file, currentDirId);
//                }
//            }
//        }
//    }
//
//    private void initializeFile(File file, Long directoryId) throws IOException {
//        // Move file to C:\work\media\
//        File newFile = new File(mediaPath + file.getParentFile().getName() + "/" + file.getName());
//        if (!newFile.exists()) {
//            Files.move(file.toPath(), newFile.toPath());
//        }
//
//        MediaFile mediaFile = new MediaFile();
//        mediaFile.setName(newFile.getName());
//        mediaFile.setDirectoryId(directoryId);
//        mediaFile.setType(getFileType(newFile));
//        mediaFile.setPath(newFile.getAbsolutePath());
//        Date createTime = new Date();
//        mediaFile.setCreateTime(createTime);
//        mediaFile.setUpdateTime(createTime);
////        mediaFile.setRealPath(newFile.getAbsolutePath());
//        mediaFileService.save(mediaFile);
//    }

//    private String getFileType(File file) {
//        try {
//            Path path = Paths.get(file.getAbsolutePath());
//            return Files.probeContentType(path);
//        } catch (Exception e) {
//            e.printStackTrace();
//            return "unknown";
//        }
//    }

    /**
     * 视频数据
     *
     * @param id       查上级(传当前实体的id)
     * @param parentId 查下级
     */
    @GetMapping("/videos")
    public AjaxResult videos(@RequestParam(required = false) Long id, @RequestParam(required = false) Long parentId) {
        // 如果 parentId 不为空，则查询指定父ID的所有文件
        if (id != null) {
            // 假设 id 已经被定义并赋值
            MediaFile mediaFile = mediaFileService.lambdaQuery().eq(MediaFile::getId, id).one();

            if (mediaFile != null && mediaFile.getParentId() != null) {
                List<MediaFile> children = mediaFileService.lambdaQuery()
                        .eq(MediaFile::getParentId, mediaFile.getParentId())
                        .list();
                return AjaxResult.success(children);
            } else {
                // 处理找不到文件或 parentId 为空的情况
                return AjaxResult.error("文件不存在或没有父级目录");
            }
        } else if (parentId != null) {
            return AjaxResult.success(mediaFileService.lambdaQuery()
                    .eq(MediaFile::getParentId, parentId)
                    .list());
        } else {
            // 如果 parentId 为空，则查找名为"视频"且无父节点的文件，然后获取其子文件列表并按更新时间降序排序
            return mediaFileService.lambdaQuery()
                    .isNull(MediaFile::getParentId)
                    .eq(MediaFile::getName, "视频")
                    .oneOpt() // 使用 oneOpt 获取 Optional 类型的结果，避免 NPE
                    .map(video -> AjaxResult.success(mediaFileService.lambdaQuery()
                            .eq(MediaFile::getParentId, video.getId())
                            .orderByDesc(MediaFile::getUpdateTime)
                            .list()))
                    .orElseGet(() -> AjaxResult.success(Collections.emptyList())); // 如果没有找到“视频”节点，则返回空列表
        }
    }

    /**
     * 置顶
     */
    @GetMapping("/toTop/{id}")
    public AjaxResult toTop(@PathVariable(value = "id") Long id) {
        MediaFile ent = new MediaFile();
        ent.setId(id);
        ent.setUpdateTime(new Date());
        mediaFileService.updateById(ent);
        return AjaxResult.success("公网ip:" + CommUtils.getPublicIp());
    }

    @GetMapping("/directories")
    public AjaxResult getDirectories(@RequestParam(required = false) Long id) {
        MediaFileVo mediaFileVo = new MediaFileVo();
        mediaFileVo.setId(id);
        if (id == null) {
            mediaFileVo.setChildren(mediaFileService.lambdaQuery().isNull(MediaFile::getParentId).orderByDesc(MediaFile::getUpdateTime).list());
        } else {
            MediaFile mediaFile = mediaFileService.getById(id);
            mediaFileVo.setName(mediaFile.getName());
            mediaFileVo.setParentId(mediaFile.getParentId());
            mediaFileVo.setChildren(mediaFileService.lambdaQuery().eq(MediaFile::getParentId, id).orderByDesc(MediaFile::getUpdateTime).list());
        }
        List<MediaFile> children = mediaFileVo.getChildren();
        for (MediaFile child : children) {
            if (child.getIsDir()) {
                continue;
            }
            String filePath = null;
            try {
                filePath = child.getPath().substring(child.getPath().indexOf("media"));
                filePath = URLEncoder.encode(filePath, "UTF-8");
            } catch (UnsupportedEncodingException e) {
                throw new RuntimeException(e);
            }
            child.setUrl(filePath);
        }
        return AjaxResult.success(mediaFileVo);
    }

    @GetMapping("/backUp/{parentId}")
    public List<MediaFile> backUp(@PathVariable Long parentId) {
        MediaFile mediaFile = mediaFileService.getById(parentId);
        parentId = mediaFile.getParentId();
        if (parentId == null) {
            return mediaFileService.lambdaQuery().isNull(MediaFile::getParentId).list();
        }
        return mediaFileService.lambdaQuery().eq(MediaFile::getParentId, parentId).list();
    }

//
//    @GetMapping("/directories/{id}/children")
//    public List<MediaFile> getChildren(@PathVariable Long id) {
//        return mediaFileService.lambdaQuery().eq(MediaFile::getParentId, id).list();
//    }
//
//    @GetMapping("/directories/{id}/parent")
//    public MediaFile getParent(@PathVariable Long id) {
//        return mediaFileService.getById(id).getParent(); // 假设MediaFile实体类中有getParent方法
//    }


//    @GetMapping("/files")
//    public List<MediaFile> getFiles(@RequestParam Long directoryId) {
//        return mediaFileService.lambdaQuery().eq(MediaFile::getDirectoryId, directoryId);
//    }

    @GetMapping("/files")
    public List<MediaFile> getFiles(@RequestParam Long directoryId) {
        return mediaFileService.lambdaQuery().eq(MediaFile::getParentId, directoryId).list();
    }

    @PostMapping("/createDirectory")
    public AjaxResult createDirectory(@RequestBody MediaFile mediaDirectory) {
        if (mediaDirectory.getParentId() == null) {
            mediaDirectory.setIsDir(true);
            mediaDirectory.setPath(mediaPath + mediaDirectory.getName() + "/");
            mediaFileService.save(mediaDirectory);
            return AjaxResult.success(mediaDirectory);
        }
        MediaFile mediaFile = mediaFileService.getById(mediaDirectory.getParentId());
        mediaDirectory.setIsDir(true);
        Date createTime = new Date();
        mediaDirectory.setCreateTime(createTime);
        mediaDirectory.setUpdateTime(createTime);
        String path = (mediaFile == null || mediaFile.getPath() == null ? mediaPath : mediaFile.getPath()) + mediaDirectory.getName() + "/";
        FileUtil.createDir(path);
        mediaDirectory.setPath(path);
        mediaFileService.save(mediaDirectory);
        return AjaxResult.success(mediaDirectory);
    }

    @GetMapping("/file/download")
    public ResponseEntity<Resource> downloadFile(@RequestParam Long fileId) {
        MediaFile mediaFile = mediaFileService.getById(fileId);
        Path path = Paths.get(mediaFile.getPath());
        Resource resource = null;
        try {
            resource = new UrlResource(path.toUri());
        } catch (MalformedURLException e) {
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/octet-stream"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + mediaFile.getName() + "\"")
                .body(resource);
    }

    @PostMapping("/deleteDirectories")
    public AjaxResult deleteDirectories(@RequestBody List<Long> ids) {

        mediaFileService.deleteBatchIds(ids);

//        mediaDirectoryService.removeBatchByIds(ids);
//
//        List<MediaFile> mediaFiles = mediaFileService.listByIds(ids);
//        for (MediaFile mediaFile : mediaFiles) {
//            FileUtil.deleteFile(mediaFile.getRealPath());
//            mediaFileService.removeById(mediaFile);
//        }
        return AjaxResult.success();
    }

    @PostMapping("/deleteFile")
    public AjaxResult deleteFile(@RequestBody List<Long> ids) {
        mediaFileService.deleteBatchIds(ids);
        return AjaxResult.success();
    }

    @PostMapping("/file/upload")
    public void uploadFiles(@RequestParam("files") MultipartFile[] files, @RequestParam(value = "id", required = false) Long id) throws IOException, NoSuchAlgorithmException {
        String uploadDir = mediaPath;
        if (id != null) {
            MediaFile parentMediaFile = mediaFileService.getById(id);
            if (parentMediaFile != null) {
                uploadDir = parentMediaFile.getPath() + "/";
            }
        }
        // 确保目录存在
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        for (MultipartFile multipartFile : files) {
            if (multipartFile.isEmpty()) {
                continue;
            }

            // 创建临时文件
            File tempFile = File.createTempFile("temp", null, dir);
            multipartFile.transferTo(tempFile);

            // 计算文件的 MD5
            String md5 = calculateMd5(tempFile);

            // 检查文件是否存在
            MediaFile existingFile = mediaFileService.getByMd5(md5); // 假设你有一个方法可以通过 MD5 获取文件
            if (existingFile == null) {
                // 文件不存在，重命名并保存
                File destFile = new File(uploadDir, md5 + "." + FileUtil.getSuffix(multipartFile.getOriginalFilename()));
                tempFile.renameTo(destFile);

                // 保存到数据库
                MediaFile mediaFile = new MediaFile();
                mediaFile.setName(multipartFile.getOriginalFilename());
                mediaFile.setParentId(id); // 可能是 null
                mediaFile.setType(multipartFile.getContentType());
                mediaFile.setPath(destFile.getAbsolutePath());
                mediaFile.setIsDir(false);
//                mediaFile.setUrl(URLEncoder.encode(destFile.getPath().replace("\\", "/").replace(mediaPath, "media/"), "UTF-8"));
                mediaFile.setUrl(destFile.getAbsolutePath().substring(destFile.getAbsolutePath().indexOf("media")));
                Date now = new Date();
                mediaFile.setCreateTime(now);
                mediaFile.setUpdateTime(now);
                mediaFile.setMd5(md5); // 保存 MD5 到数据库
                mediaFileService.save(mediaFile);
                //生成封面
                String imgPath = destFile.getParent() + File.separator + "coverImg.jpg";
                if (!new File(imgPath).exists()) {
                    try {
                        VideoToImageUtil.getVideoPictureAtTime(destFile.getAbsolutePath(), imgPath, 5);
                    } catch (Exception e) {
                    }
                }
            } else {
                // 文件已存在，可以选择删除临时文件或做其他处理
                tempFile.delete();
                // 更新现有记录的时间戳或其他信息
                existingFile.setUpdateTime(new Date());
                mediaFileService.updateById(existingFile);
            }
        }
    }

    private String calculateMd5(File file) throws NoSuchAlgorithmException, IOException {
        MessageDigest digest = MessageDigest.getInstance("MD5");
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] byteArray = new byte[1024];
            int bytesCount;
            while ((bytesCount = fis.read(byteArray)) != -1) {
                digest.update(byteArray, 0, bytesCount);
            }
        }
        byte[] bytes = digest.digest();
        StringBuilder sb = new StringBuilder();
        for (byte aByte : bytes) {
            sb.append(Integer.toString((aByte & 0xff) + 0x100, 16).substring(1));
        }
        return sb.toString();
    }


//    @GetMapping("/download/{id}")
//    @ResponseBody
//    public ResponseEntity<Object> downloadFile(@PathVariable(name = "id") String id) throws IOException {
//        Fiction fiction = fictionService.getById(id);
//        File file = new File(fiction.getRealPath());
//        InputStreamResource resource = new InputStreamResource(Files.newInputStream(file.toPath()));
//        HttpHeaders headers = new HttpHeaders();
//        String fileName = fiction.getBookName();
//        try {
//            fileName = URLEncoder.encode(fiction.getBookName(), StandardCharsets.UTF_8.toString());
//        } catch (UnsupportedEncodingException ignored) {
//        }
//        headers.add("Content-Disposition", String.format("attachment;filename=\"%s", fileName));
//        headers.add("Cache-Control", "no-cache,no-store,must-revalidate");
//        headers.add("Pragma", "no-cache");
//        headers.add("Expires", "0");
//
//        return ResponseEntity.ok()
//                .headers(headers)
//                .contentLength(file.length())
//                .contentType(MediaType.parseMediaType("application/txt"))
//                .body(resource);
//    }

}
