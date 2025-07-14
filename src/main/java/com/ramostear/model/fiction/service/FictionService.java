package com.ramostear.model.fiction.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ramostear.model.fiction.domain.Fiction;
import com.ramostear.model.fiction.domain.FictionCategories;
import com.ramostear.util.AjaxResult;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @author Mi
 * @description 针对表【fiction】的数据库操作Service
 * @createDate 2023-12-29 22:30:05
 */
public interface FictionService extends IService<Fiction> {
    Page<Fiction> pageList(String type, int currentPage, int pageSize);

    List<Fiction> selList(String type);

    AjaxResult addfiction(Fiction fiction);

    AjaxResult updatefiction(Fiction fiction);

    Fiction detailfiction(Fiction id);

    AjaxResult delFiction(Long id);

    AjaxResult delFictionBatch(List<Long> fictionIds);

    AjaxResult updateTime(Long id);

    List<FictionCategories> selCategories();

    List<Fiction> searchBookByName(String fictionName);

    AjaxResult upload(MultipartFile file);

    AjaxResult uploads(MultipartFile[] files);

    Fiction findByMd5(String md5Checksum);

    /**
     * 转换小说
     */
    void convertFiction(Fiction fiction);
}
