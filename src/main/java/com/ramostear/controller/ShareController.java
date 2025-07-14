package com.ramostear.controller;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ramostear.base.Constant;
import com.ramostear.model.share.domain.Share;
import com.ramostear.model.share.mapper.ShareMapper;
import com.ramostear.model.share.service.impl.ShareServiceImpl;
import com.ramostear.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Date;
import java.util.List;

/**
 * 分享控制层
 */
@RestController
@RequestMapping("/share")
@Api(tags = "分享/收藏")
public class ShareController {

    @Value("${file.upload.root.dir.share-path}")
    String sharePath;

    @Autowired
    private ShareServiceImpl shareServiceImpl;

    @Autowired
    private ShareMapper shareMapper;

    @GetMapping("/index")
    public ModelAndView index(Model model) {
        return new ModelAndView("shares");
    }

    @ApiOperation("上传文件")
    @PostMapping("/upload")
    public String uploadFile(@RequestParam("file") MultipartFile file) {
        File convertFile = new File(sharePath + file.getOriginalFilename());
        if (convertFile.exists()) {
            return "文件已存在";
        }
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(convertFile);
            fileOutputStream.write(file.getBytes());
            fileOutputStream.close();
        } catch (IOException e) {
            e.printStackTrace();
            return "上传失败 " + e.getLocalizedMessage();
        }

//        String fileName = fileStorageService.storeFile(file);

        String fileDownloadUri = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/downloadFile/")
                .path(file.getOriginalFilename())
                .toUriString();

        Share share = new Share();
        Date updateTime = new Date();
        share.setUpdateTime(updateTime);
        if (StringUtil.isEmpty(share.getUrl())) {
            share.setUrl(fileDownloadUri);
        }
        shareServiceImpl.saveOrUpdate(share);

        System.out.println("fileDownloadUri = " + fileDownloadUri);
        return "上传成功";
    }

    @ApiOperation("添加分享/收藏")
    @PostMapping("/add")
    public String add(@RequestBody Share share) {
        Date updateTime = new Date();
        share.setUpdateTime(updateTime);
        if (StringUtil.isEmpty(share.getUrl())) {
            share.setUrl(StringUtil.matchLink(share.getContent()));
        }
        return shareServiceImpl.saveOrUpdate(share) ? "添加成功" : "添加失败";
    }

    @ApiOperation("批量添加分享/收藏")
    @PostMapping("/adds")
    public String adds(@RequestBody List<Share> shares) {
        for (Share share : shares) {
            if (StringUtil.isEmpty(share.getUrl())) {
                share.setUrl(StringUtil.matchLink(share.getContent()));
            }
            Date updateTime = new Date();
            share.setUpdateTime(updateTime);
        }
        return shareServiceImpl.saveBatch(shares) ? "添加成功" : "添加失败";
    }

    @ApiOperation("置顶分享")
    @GetMapping("/toTop/{id}")
    public String toTop(@PathVariable(value = "id") Integer id) {
        LambdaUpdateWrapper<Share> up = new LambdaUpdateWrapper<>();
        up.eq(Share::getId, id).set(Share::getUpdateTime, new Date());
        return shareServiceImpl.update(up) ? "置顶成功" : "置顶失败";
    }

    @ApiOperation("获取所有分享/收藏列表")
    @GetMapping("/items")
    public List<Share> getAllItems() {
        return shareServiceImpl.getAllItems();
    }

    @ApiOperation("删除分享/收藏")
    @GetMapping("/del/{id}")
    public String del(@PathVariable("id") Integer id) {
        Share ent = new Share();
        ent.setId(id);
        ent.setDelFlag(Constant.DEL_FLAG_DELETE);
        ent.setDelTime(new Date());
        return shareServiceImpl.updateById(ent) ? "删除成功" : "删除失败";
    }

    @ApiOperation("撤销删除")
    @GetMapping("/undoDel/{pwd}")
    public String undoDel(@PathVariable("pwd") String pwd) {
        if (pwd == null || !pwd.equals("aptx4869")) {
            return null;
        }
        Share ent = shareMapper.selLatelyDelShare();
        if (ent != null) {
            ent.setDelFlag(Constant.DEL_FLAG_UN_DELETE);
            ent.setDelTime(null);
            ent.setUpdateTime(new Date());
            shareMapper.updateById(ent);
        }
        return "撤销成功";
    }
}
