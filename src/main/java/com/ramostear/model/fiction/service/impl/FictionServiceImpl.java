package com.ramostear.model.fiction.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ramostear.base.Constant;
import com.ramostear.model.fiction.domain.Fiction;
import com.ramostear.model.fiction.domain.FictionCategories;
import com.ramostear.model.fiction.domain.FictionChapterContent;
import com.ramostear.model.fiction.mapper.FictionChapterContentMapper;
import com.ramostear.model.fiction.mapper.FictionMapper;
import com.ramostear.model.fiction.service.FictionCategoriesService;
import com.ramostear.model.fiction.service.FictionChapterContentService;
import com.ramostear.model.fiction.service.FictionService;
import com.ramostear.util.AjaxResult;
import com.ramostear.util.FileUtil;
import com.ramostear.util.GsonUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

/**
 * @author Mi
 * @description 针对表【fiction】的数据库操作Service实现
 * @createDate 2023-12-29 22:30:05
 */
@Service
public class FictionServiceImpl extends ServiceImpl<FictionMapper, Fiction> implements FictionService {


    @Value("${file.upload.root.dir.fiction-path}")
    private String fileUploadFiction;
    @Resource
    private FictionMapper fictionMapper;
    @Resource
    private FictionChapterContentMapper fictionChapterContentMapper;
    @Resource
    private FictionChapterContentService chapterContentService;
    @Resource
    private FictionCategoriesService fictionCategoriesService;

    @Override
    public Page<Fiction> pageList(String categories, int currentPage, int pageSize) {
        Page<Fiction> page = new Page<>(currentPage, pageSize);
        fictionMapper.selectPage(page, null); // 第二个参数是条件构造器，这里传null表示无条件
        return page;
    }

    public List<Fiction> selList1(String categories) {
        List<Fiction> fictions = fictionMapper.selectList1(categories);
        System.out.println(GsonUtils.toJson(fictions));
        return fictions;
    }

    @Override
    public List<Fiction> selList(String categories) {
        if (StringUtils.isEmpty(categories) || StringUtils.equals(categories, "-1")) {
            LambdaQueryWrapper<Fiction> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.orderByDesc(Fiction::getUpdateTime).orderByDesc(Fiction::getCategories); // ctCategories进行排序
            return list(queryWrapper);
        }
        LambdaQueryWrapper<Fiction> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Fiction::getCategories, categories).orderByDesc(Fiction::getUpdateTime)
                .eq(Fiction::getDel_flag, Constant.DEL_FLAG_UN_DELETE);
        return fictionMapper.selectList(queryWrapper);
    }

    @Override
    public AjaxResult addfiction(Fiction fiction) {
        return this.save(fiction) ? AjaxResult.success("保存成功") : AjaxResult.error("保存失败");
    }

    @Override
    public AjaxResult updatefiction(Fiction fiction) {
        return this.save(fiction) ? AjaxResult.success("更新成功") : AjaxResult.error("更新失败");
    }

    @Override
    public Fiction detailfiction(Fiction fiction) {
        LambdaQueryWrapper<Fiction> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Fiction::getId, fiction.getId())
                .eq(Fiction::getDel_flag, Constant.DEL_FLAG_UN_DELETE);
        return fictionMapper.selectOne(queryWrapper);
    }

    @Transactional
    @Override
    public AjaxResult delFiction(Long id) {
        //伪删除
//        LambdaUpdateWrapper<Fiction> updateWrapper = new LambdaUpdateWrapper<>();
//        updateWrapper.eq(Fiction::getId, id).set(Fiction::getDel_flag, Constant.DEL_FLAG_UN_DELETE);
//        return fictionMapper.update(updateWrapper) > 0 ? AjaxResult.success("删除成功") : AjaxResult.error("删除失败");
        //真删除
        try {
            Fiction fiction = getById(id);
            if (fiction.isCollect()) {
                return AjaxResult.error("收藏中的书籍不能删除:" + fiction.getBookName());
            }
            FileUtil.deleteFile(fiction.getRealPath());
            fictionMapper.deleteById(id);
            LambdaQueryWrapper<FictionChapterContent> del = new LambdaQueryWrapper<>();
            del.eq(FictionChapterContent::getFictionId, id);
            fictionChapterContentMapper.delete(del);
            return AjaxResult.success("物理删除成功");
        } catch (Exception e) {
            // 标记当前事务为回滚状态 在文件删除失败时回滚数据库操作（确保数据库和文件系统中的数据保持一致），你可以在捕获异常后调用
            // TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();。这会确保即使在删除文件时出错，数据库中的删除操作也会被撤销。
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return AjaxResult.error("物理删除失败");
        }
    }

    @Override
    public AjaxResult delFictionBatch(List<Long> fictionIds) {
        List<Fiction> fictions = this.listByIds(fictionIds);
        for (Fiction fiction : fictions) {
            if (fiction.isCollect()) {
                return AjaxResult.error("收藏中的书籍不能删除:" + fiction.getBookName());
            }
            FileUtil.deleteFile(fiction.getRealPath());
            fictionMapper.deleteById(fiction.getId());
            LambdaQueryWrapper<FictionChapterContent> del = new LambdaQueryWrapper<>();
            del.eq(FictionChapterContent::getFictionId, fiction.getId());
            fictionChapterContentMapper.delete(del);
        }
//        fictionMapper.deleteBatchIds(fictionIds);
//        fictionChapterContentMapper.deleteBatchIds(fictionIds);
        return AjaxResult.success("删除成功!!!");
    }

    @Override
    public AjaxResult updateTime(Long id) {
        LambdaUpdateWrapper<Fiction> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Fiction::getId, id).set(Fiction::getUpdateTime, new Date());
        return fictionMapper.update(updateWrapper) > 0 ? AjaxResult.success("置顶成功") : AjaxResult.error("置顶失败");
    }

    @Override
    public List<FictionCategories> selCategories() {
//        QueryWrapper<Fiction> queryWrapper = new QueryWrapper<>();
//        queryWrapper.select("DISTINCT categories"); // 指定去重查询的字段
//        return fictionMapper.selectList(queryWrapper);
        return fictionCategoriesService.list();
    }

    @Override
    public List<Fiction> searchBookByName(String fictionName) {
        LambdaQueryWrapper<Fiction> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(Fiction::getBookName, fictionName);
        return fictionMapper.selectList(queryWrapper);
    }

    @Override
    @Transactional
    public AjaxResult upload(MultipartFile file) {

        try {
            String oldName = file.getOriginalFilename();
            if (oldName == null) {
                throw new IOException("OriginalFilename为空");
            }
            String newName = UUID.randomUUID() + oldName.substring(oldName.lastIndexOf("."));
            file.transferTo(new File(fileUploadFiction, newName));
            Fiction ent = new Fiction();
            Date updateTime = new Date();
            ent.setUpdateTime(updateTime);
            ent.setBookName(file.getOriginalFilename());
            ent.setRealPath(fileUploadFiction + newName);
            this.save(ent);
            Long id = ent.getId();
            // todo 解析小说文件
//            if (ent.getRealPath().endsWith(".txt")) {
//                AtomicReference<Integer> sort = new AtomicReference<>(0);
//                String fileEncoding = FileUtil.ENCODING_UTF_8;
//                if (FileUtil.readFirstNLines(ent.getRealPath(), 20, true).contains("�")) {
//                    fileEncoding = FileUtil.ENCODING_GBK;
//                }
//                FileUtil.readNovelTextFile(ent.getRealPath(), fileEncoding, (title, content) -> {
//                    FictionChapterContent chapterContentEnt = new FictionChapterContent();
//                    chapterContentEnt.setFictionId(id);
//                    chapterContentEnt.setTitle(title);
//                    chapterContentEnt.setSort(sort.getAndSet(sort.get() + 1));
//                    chapterContentEnt.setContent(content);
//                    chapterContentService.saveOrUpdate(chapterContentEnt);
//                });
//            }
        } catch (IOException e) {
            return AjaxResult.error("写文件失败:" + e.getLocalizedMessage());
        }
        return AjaxResult.success("文件上传成功");
    }

    @Override
    @Transactional
    public AjaxResult uploads(MultipartFile[] files) {

        for (MultipartFile file : files) {
            if (!file.isEmpty()) {
//                try {
//                    // 计算文件的MD5
//                    String md5Hex = DigestUtils.md5DigestAsHex(file.getInputStream());
//                    // 构建新的文件名
//                    String originalFilename = Objects.requireNonNull(file.getOriginalFilename());
//                    String fileName = md5Hex + originalFilename.substring(originalFilename.lastIndexOf("."));
//                    // 保存文件到服务器
//                    Path path = Paths.get(fileUploadFiction + fileName);
//                    file.transferTo(path);
//                    System.out.println(path.toString()+"  path.toString()");
//                } catch (Exception e) {
//                    e.printStackTrace();
//                    return AjaxResult.error("上传失败" + e.getLocalizedMessage());
//                }
                String oldName = file.getOriginalFilename();
                try {
                    if (oldName == null) {
                        throw new IOException("OriginalFilename为空");
                    }
                    String newName = UUID.randomUUID() + oldName.substring(oldName.lastIndexOf("."));
                    File destFile = new File(fileUploadFiction, newName);
                    file.transferTo(destFile);

                    String md5Checksum = FileUtil.getMD5Checksum(destFile);
                    Fiction fiction = findByMd5(md5Checksum);
                    if (fiction != null) {
                        FileUtil.deleteFile(destFile);
                        fiction.setUpdateTime(new Date());
                        this.saveOrUpdate(fiction);
                        continue;
                    }
                    Fiction ent = new Fiction();
                    ent.setUpdateTime(new Date());
                    ent.setMd5(md5Checksum);
                    ent.setBookName(file.getOriginalFilename());
                    ent.setRealPath(fileUploadFiction + newName);
                    ent.setFileLength(FileUtil.getFileSize(destFile, FileUtil.SizeUnit.KB));
                    this.save(ent);
                    Long id = ent.getId();
                    if (ent.getRealPath().endsWith(".txt")) {
                        // todo 解析小说文件
//                        AtomicReference<Integer> sort = new AtomicReference<>(0);
//                        String fileEncoding = FileUtil.ENCODING_UTF_8;
//                        if (FileUtil.readFirstNLines(ent.getRealPath(), 20, true).contains("�")) {
//                            fileEncoding = FileUtil.ENCODING_GBK;
//                        }
//                        FileUtil.readNovelTextFileEx(ent.getRealPath(), fileEncoding, (title, content) -> {
//                            FictionChapterContent chapterContentEnt = new FictionChapterContent();
//                            chapterContentEnt.setFictionId(id);
//                            String title1 = title == null ? ent.getBookName() : title;
//                            if (title1.length() > 200) {
//                                title1 = title1.substring(0, 200) + "...";
//                                content = title1.substring(200) + content;
//                            }
//                            chapterContentEnt.setTitle(title1);
//                            chapterContentEnt.setSort(sort.getAndSet(sort.get() + 1));
//                            chapterContentEnt.setContent(content);
//                            chapterContentService.saveOrUpdate(chapterContentEnt);
//                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    return AjaxResult.error("写文件失败:" + oldName + "\n" + e.getLocalizedMessage());
                }
            }
        }
        return AjaxResult.success("文件上传成功");
    }

    @Override
    public Fiction findByMd5(String md5Checksum) {
        if (md5Checksum != null) {
            LambdaQueryWrapper<Fiction> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Fiction::getMd5, md5Checksum);
            return this.getOne(queryWrapper);
        }
        return null;
    }

    @Override
    public void convertFiction(Fiction ent) {

        AtomicReference<Integer> sort = new AtomicReference<>(0);
        String fileEncoding = FileUtil.ENCODING_UTF_8;
        try {
            if (FileUtil.readFirstNLines(ent.getRealPath(), 20, true).contains("�")) {
                fileEncoding = FileUtil.ENCODING_GBK;
            }
            FileUtil.readNovelTextFileEx(ent.getRealPath(), fileEncoding, (title, content) -> {
                FictionChapterContent chapterContentEnt = new FictionChapterContent();
                chapterContentEnt.setFictionId(ent.getId());
                String title1 = title == null ? ent.getBookName() : title;
                if (title1.length() > 200) {
                    title1 = title1.substring(0, 200) + "...";
                    content = title1.substring(200) + content;
                }
                chapterContentEnt.setTitle(title1);
                chapterContentEnt.setSort(sort.getAndSet(sort.get() + 1));
                chapterContentEnt.setContent(content);
                chapterContentService.saveOrUpdate(chapterContentEnt);
            });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
