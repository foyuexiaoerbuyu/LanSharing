package com.ramostear.model.music.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ramostear.base.Constant;
import com.ramostear.model.music.domain.Music;
import com.ramostear.model.music.domain.MusicTag;
import com.ramostear.model.music.domain.dto.SearchMusicDTO;
import com.ramostear.model.music.mapper.MusicMapper;
import com.ramostear.model.music.service.MusicService;
import com.ramostear.model.music.utils.RandomImageUrl;
import com.ramostear.util.AjaxResult;
import com.ramostear.util.FileUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * @author Mi
 * @description 针对表【music(小说表)】的数据库操作Service实现
 * @createDate 2024-05-12 12:05:58
 */
@Service
public class MusicServiceImpl extends ServiceImpl<MusicMapper, Music> implements MusicService {

    @Value("${file.upload.root.dir.music-prefix}")
    String musicPrefix;
    @Value("${file.upload.root.dir.musics-path}")
    String musicPath;
    @Resource
    MusicMapper musicMapper;
    @Resource
    MusicTagServiceImpl musicTagService;

    /**
     * 延时初始化文件夹
     */
    @PostConstruct
    public void initFileRepository() {
        // 判断文件夹是否存在，不存在就创建
        System.out.println("延时初始化音乐文件夹");
        File initDir = new File(musicPath + "init/");
        FileUtil.createDir(initDir.getPath());
        File[] initDirFiles = initDir.listFiles();
        if (initDirFiles == null) {
            return;
        }
        List<MusicTag> list = musicTagService.list();
        for (File dirFile : initDirFiles) {
            if (dirFile.isDirectory()) {
                File[] files = dirFile.listFiles();
                if (files == null) {
                    continue;
                }
                for (File file : files) {
                    String oldName = file.getName();
                    String suffix = FileUtil.getSuffix(oldName);
                    if (!Constant.music_suffix.contains(suffix)) {
                        continue;
                    }
                    String newName = UUID.randomUUID() + "." + suffix;
                    Date currTime = new Date();
                    Long tagId = null;
                    String tagName = file.getParentFile().getName();
                    for (MusicTag musicTag : list) {
                        if (musicTag.getTagName().equals(tagName)) {
                            tagId = musicTag.getId();
                            break;
                        }
                    }
                    if (tagId == null) {
                        MusicTag musicTag = new MusicTag();
                        musicTag.setTagName(tagName);
                        musicTag.setCreateTime(new Date());
                        musicTagService.save(musicTag);
                        tagId = musicTag.getId();
                        list.add(musicTag);
                    }
                    FileUtil.moveAndRenameFile(file.getPath(), musicPath, newName);
                    Music ent = new Music();
                    ent.setTagId(tagId);
                    ent.setImgUrl(RandomImageUrl.random());
                    ent.setSuffix(suffix);
                    ent.setCreateTime(currTime);
                    ent.setUpdateTime(currTime);
                    ent.setName(file.getName());
                    ent.setRealPath(musicPath + newName);
                    ent.setUrl(musicPrefix + newName);
                    this.save(ent);
                }
            }
        }
    }

    /**
     * @param files   上传的文件 为空情况下根据标签查询数据
     * @param tagName 标签
     * @param tagId   标签id
     */
    @Override
    public AjaxResult uploadMusicFile(MultipartFile[] files, String tagName, Long tagId) {

        // 在这里处理文件上传和接收按钮名称和标签的逻辑
        if (files != null) {
            System.out.println("上传的文件数量: " + files.length);
        }
        System.out.println("按钮名称: " + tagName);
        System.out.println("按钮ID: " + tagId);

        if (files == null) {
            //根据标签查询音乐数据
            return AjaxResult.success(selListByTag(tagName));
        }

        try {
            for (MultipartFile file : files) {
                if (!file.isEmpty()) {
                    String oldName = file.getOriginalFilename();
                    if (oldName == null) {
                        throw new IOException("OriginalFilename为空");
                    }
                    String newName = UUID.randomUUID() + oldName.substring(oldName.lastIndexOf("."));
                    file.transferTo(new File(musicPath, newName));
                    Date currTime = new Date();
                    Music ent = new Music();
                    ent.setTagId(tagId);
                    ent.setImgUrl(RandomImageUrl.random());
                    ent.setSuffix(FileUtil.getSuffix(oldName));
                    ent.setCreateTime(currTime);
                    ent.setUpdateTime(currTime);
                    ent.setName(file.getOriginalFilename());
                    ent.setRealPath(musicPath + newName);
                    ent.setUrl(musicPrefix + newName);
                    this.save(ent);
                }
            }
            return AjaxResult.success("保存文件成功");
        } catch (IOException e) {
            return AjaxResult.error("保存文件失败:" + e.getLocalizedMessage());
        }
    }

    @Override
    public List<Music> selListByTag(String tagName) {
        return musicMapper.selListByTag1(tagName);
    }

    @Override
    public AjaxResult startClassify() {
        List<Music> list = musicMapper.selectMusics();
        FileUtil.createDir(musicPath + "Classify/");
        for (Music music : list) {
            if (FileUtil.exists(music.getRealPath())) {
                //移动文件到 musicPath + "Classify/" 文件夹
                FileUtil.moveAndRenameFile(music.getRealPath(), musicPath + "Classify/" + music.getTagName() + music.getTagId() + "/", music.getName());
//                System.out.println(musicPath + "Classify/" + music.getTagName() + music.getTagId() + "/" + music.getName());
            }
        }
        return AjaxResult.success();
    }

    @Override
    public List<Music> searchMusics(SearchMusicDTO searchMusicDTO) {
        LambdaQueryWrapper<Music> query = new LambdaQueryWrapper<>();
        query.like(Music::getName, searchMusicDTO.getMusicName());
//        musicMapper.searchMusics(searchMusicDTO)
        return list(query);
    }
}
