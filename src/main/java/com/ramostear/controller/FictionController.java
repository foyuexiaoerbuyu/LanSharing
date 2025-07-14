package com.ramostear.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ramostear.model.fiction.domain.Fiction;
import com.ramostear.model.fiction.domain.FictionCategories;
import com.ramostear.model.fiction.domain.FictionChapterContent;
import com.ramostear.model.fiction.mapper.FictionChapterContentMapper;
import com.ramostear.model.fiction.service.FictionService;
import com.ramostear.util.AjaxResult;
import com.ramostear.util.FictionUtil;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 小说
 */
@Api(tags = "小说")
@RestController
@RequestMapping("/fiction")
public class FictionController {

    @Autowired
    private FictionService fictionService;
    /*//章节目录表暂时用不到,直接在内容表里查就行
    @Autowired
    private FictionChapterMapper fictionChapterMapper;*/
    @Autowired
    private FictionChapterContentMapper fictionChapterContentMapper;


    @RequestMapping("/index")
    public ModelAndView index() {
        return new ModelAndView("fiction/index");
    }

    /**
     * 收藏/取消收藏小说
     */
    @GetMapping("/collectFiction/{fictionId}")
    public AjaxResult collectFiction(Model model, @PathVariable(value = "fictionId") long fictionId) {
        Fiction fiction = fictionService.getById(fictionId);
        fiction.setCollect(!fiction.isCollect());
        fictionService.updateById(fiction);
        return AjaxResult.success(fiction.isCollect()?"已收藏":"已取消收藏");
    }

    /**
     * 小说详情
     */
    @GetMapping("/fictionDetails/{fictionId}")
    public ModelAndView details(Model model, @PathVariable(value = "fictionId") long fictionId) {
        //小说信息
        Fiction fiction = fictionService.getById(fictionId);
        model.addAttribute("bookId", fiction.getId());
        model.addAttribute("bookName", fiction.getBookName());
        //章节列表
        List<Map<String, Object>> fictionChapters = fictionChapterContentMapper.selectIdAndTitleByFictionId(fictionId);
        if (fictionChapters == null || fictionChapters.isEmpty()) {
            fictionService.convertFiction(fiction);
            fictionChapters = fictionChapterContentMapper.selectIdAndTitleByFictionId(fictionId);
        }
        model.addAttribute("fictionChapter", !fictionChapters.isEmpty() ? fictionChapters : new ArrayList<Map<String, Object>>());
        FictionChapterContent fictionChapterContent;
        if (fiction.getLastRead() != 0) {
            fictionChapterContent = fictionChapterContentMapper.selectById(fiction.getLastRead());
        } else if (!fictionChapters.isEmpty()) {
            fictionChapterContent = fictionChapterContentMapper.selectById((Long) fictionChapters.get(0).get("id"));
        } else {
            LambdaQueryWrapper<FictionChapterContent> fcq = new LambdaQueryWrapper<>();
            fcq.eq(FictionChapterContent::getFictionId, fictionId).last("LIMIT 1");
            fictionChapterContent = fictionChapterContentMapper.selectOne(fcq);
        }
        fiction.setLastRead(fictionChapterContent.getId());
        fictionService.saveOrUpdate(fiction);
        //章节标题
        model.addAttribute("chapterTitle", !fictionChapters.isEmpty() ? fictionChapterContent.getTitle() : "");
        //第一章内容
        model.addAttribute("chapterContent", !fictionChapters.isEmpty() ? fictionChapterContent : "");

//        model.addAttribute("chapterContentDatas", !fictionChapters.isEmpty() ? fictionChapterContent : "");

        model.addAttribute("lastReadId", fiction.getLastRead());

        return new ModelAndView("fiction/fictionContent");
    }

    @RequestMapping("/directory/{ficationId}")
    public ModelAndView fictionDirectory(@PathVariable("ficationId") String ficationId) {
        System.out.println("ficationId = " + ficationId);
        return new ModelAndView("fictionDirectory");
    }

    /*查找下一章数据 修改Limit参数可查询多章数据*/
    @GetMapping("/selListLimit1/{ficationId}")
    public List<FictionChapterContent> selListLimit1(@PathVariable("ficationId") Long ficationId) {
        Fiction fiction = fictionService.getById(ficationId);
        List<FictionChapterContent> contents = fictionChapterContentMapper.selListLimit3(ficationId, fiction.getLastRead());
        if (contents != null && !contents.isEmpty()) {
            fiction.setLastRead(contents.get(contents.size() - 1).getId());
            fictionService.saveOrUpdate(fiction);
        }
        return contents;
    }

    @GetMapping("/fiction")
    public ModelAndView fiction(Model model) {
        List<Map<String, Object>> value = FictionUtil.convertListToJsonUsingStream(fictionService.selList(null));
//        model.addAttribute("categories", fictionCategoriesService.list());
        model.addAttribute("datas", value);
        return new ModelAndView("fiction/fiction");
    }

    @GetMapping("/fictions/{searchInput}")
    public ModelAndView fictions(@RequestParam(required = false) String searchInput, Model model) {
//        List<Map<String, Object>> value = FictionUtil.convertListToJsonUsingStream(fictionService.selList(null));
        List<Fiction> datas;
        if (searchInput != null && !searchInput.isEmpty()) {
            datas = fictionService.searchBookByName(searchInput);
        } else {
            datas = fictionService.selList("-1");
        }
        model.addAttribute("datas", datas);
        return new ModelAndView("fiction/fictions");
    }

    /**
     * 没用着 分页查询
     */
    @GetMapping("/pageList/{type}")
    @ResponseBody
    @Deprecated
    public AjaxResult pageList(@PathVariable String type, int currentPage, int pageSize) {
        return AjaxResult.success(fictionService.pageList(type, currentPage, pageSize));
    }

    @GetMapping("/selList/{type}")
    @ResponseBody
    public List<Fiction> selList(@PathVariable String type) {
        return fictionService.selList(type);
    }

    @GetMapping("/selList")
    @ResponseBody
    public String selList() {
        return FictionUtil.convertListToJsonUsingStreamStr(fictionService.selList(null));
    }

    @GetMapping("/selCategories")
    @ResponseBody
    public List<FictionCategories> selCategories() {
        return fictionService.selCategories();
    }

//    /**
//     * 没用着
//     */
//    @PostMapping("/add")
//    @ResponseBody
//    @Deprecated
//    public AjaxResult add(@RequestBody Fiction fiction) {
//        return fictionService.addfiction(fiction);
//    }
//
//    /**
//     * 没用着
//     */
//    @PostMapping("/updateFiction")
//    @ResponseBody
//    @Deprecated
//    public AjaxResult updateFiction(@RequestBody Fiction fiction) {
//        return fictionService.updatefiction(fiction);
//    }

//    @PostMapping("/saveOrUpdate")
//    @ResponseBody
//    public AjaxResult saveOrUpdate(@RequestBody Fiction fiction) {
//        fiction.setUpdateTime(System.currentTimeMillis());
//        return AjaxResult.success(fictionService.saveOrUpdate(fiction));
//    }

    /**
     * 删除小说
     */
    @GetMapping("/delFiction/{fictionId}")
    @ResponseBody
    public AjaxResult delFiction(@PathVariable Long fictionId) {
        return fictionService.delFiction(fictionId);
    }

    /**
     * 批量删除小说
     */
    @PostMapping("/delFictionBatch")
    @ResponseBody
    public AjaxResult delFictionBatch(@RequestBody List<Long> fictionIds) {
        return fictionService.delFictionBatch(fictionIds);
    }

    /**
     * 更新小说更新时间
     */
    @GetMapping("/updateTime/{fictionId}")
    @ResponseBody
    public AjaxResult updateTime(@PathVariable Long fictionId) {
        return fictionService.updateTime(fictionId);
    }

    /**
     * 查找小说
     */
    @GetMapping("/searchFictionByName/{fictionName}")
    @ResponseBody
    public AjaxResult searchBookByName(@PathVariable String fictionName) {
        List<Fiction> fictions = fictionService.searchBookByName(fictionName);
        if (fictions != null && !fictions.isEmpty()) {
            return AjaxResult.success(fictions);
        }
        return AjaxResult.error("未找到相关书籍");
    }

    /**
     * 小说章节目录 app用
     */
    @GetMapping("/appSelChapterById/{fictionId}")
    @ResponseBody
    public List<Map<String, Object>> selChapterById(Model model, @PathVariable(value = "fictionId") long fictionId) {
        return fictionChapterContentMapper.selectIdAndTitleByFictionId(fictionId);
//        LambdaQueryWrapper<FictionChapter> chapterLambdaQueryWrapper = new LambdaQueryWrapper<>();
//        chapterLambdaQueryWrapper.eq(FictionChapter::getFictionId, fictionId).orderByAsc(FictionChapter::getId);
//        return fictionChapterMapper.selectList(chapterLambdaQueryWrapper);
    }

    /**
     * app用 上一章内容
     *
     * @param fictionId 小说id
     * @param chapterId 章节id
     */
    @GetMapping("/appSelPrevChapterById/{fictionId}/{chapterId}")
    @ResponseBody
    public FictionChapterContent appSelPrevChapterById(@PathVariable(value = "fictionId") long fictionId, @PathVariable(value = "chapterId") long chapterId) {
        LambdaQueryWrapper<FictionChapterContent> query = new LambdaQueryWrapper<>();
        query.eq(FictionChapterContent::getFictionId, fictionId);
        query.lt(FictionChapterContent::getId, chapterId);
        query.orderByDesc(FictionChapterContent::getId);
        query.last("limit 1");
        FictionChapterContent chapterContent = fictionChapterContentMapper.selectOne(query);
        if (chapterContent != null) {
            LambdaUpdateWrapper<Fiction> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(Fiction::getId, fictionId).set(Fiction::getLastRead, chapterContent.getId());
            fictionService.update(updateWrapper);
        }
        return chapterContent;
    }

    /**
     * app用 下一章内容
     */
    @GetMapping("/appSelNextChapterById/{fictionId}/{chapterId}")
    @ResponseBody
    public FictionChapterContent appSelNextChapterById(@PathVariable(value = "fictionId") long fictionId, @PathVariable(value = "chapterId") long chapterId) {
        LambdaQueryWrapper<FictionChapterContent> query = new LambdaQueryWrapper<>();
        query.eq(FictionChapterContent::getFictionId, fictionId);
        query.gt(FictionChapterContent::getId, chapterId);
        query.orderByAsc(FictionChapterContent::getId);
        query.last("limit 1");
        FictionChapterContent chapterContent = fictionChapterContentMapper.selectOne(query);
        if (chapterContent != null) {
            LambdaUpdateWrapper<Fiction> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(Fiction::getId, fictionId).set(Fiction::getLastRead, chapterContent.getId());
            fictionService.update(updateWrapper);
        }
        return chapterContent;
    }

    /**
     * app用 查询特定章节内容
     */
    @GetMapping("/appSelAppointById/{fictionId}/{chapterId}")
    @ResponseBody
    public FictionChapterContent appSelAppointById(@PathVariable(value = "fictionId") long fictionId,
                                                   @PathVariable(value = "chapterId") long chapterId) {
        LambdaQueryWrapper<FictionChapterContent> query = new LambdaQueryWrapper<>();
        query.eq(FictionChapterContent::getFictionId, fictionId);
        if (chapterId != -1) {
            query.eq(FictionChapterContent::getId, chapterId);
        }
        query.orderByAsc(FictionChapterContent::getId);
        query.last("limit 1");
        FictionChapterContent chapterContent = fictionChapterContentMapper.selectOne(query);

        if (chapterContent != null) {
            LambdaUpdateWrapper<Fiction> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(Fiction::getId, fictionId).set(Fiction::getLastRead, chapterContent.getId());
            fictionService.update(updateWrapper);
        }

        return chapterContent;
    }

//    /**
//     * 小说详情  这个暂时不行 目前使用: com/ramostear/application/controller/FileController.java:138
//     */
//    @GetMapping("/fictionDetails/{fictionId}")
//    public String details(Model model, @PathVariable(value = "fictionId") long fictionId) {
//
//        LambdaQueryWrapper<FictionChapter> chapterQr = new LambdaQueryWrapper<>();
//        chapterQr.eq(FictionChapter::getFictionId, fictionId).orderByAsc(FictionChapter::getId);
//        List<FictionChapter> fictionChapters = fictionChapterMapper.selectList(chapterQr);
//        model.addAttribute("fictionChapter", fictionChapters);
//
////        fictionChapterContentMapper.selectById(fictionChapters.get(0).getId())
////        LambdaQueryWrapper<FictionChapterContent> chapterContentQr = new LambdaQueryWrapper<>();
////        chapterContentQr.eq(FictionChapterContent::getFictionId, fictionId);
////        fictionChapterContentMapper.selectOne(chapterContentQr);
//
////        model.addAttribute("chapterContent", !fictionChapters.isEmpty() ? fictionChapters.get(0) : "");
//        model.addAttribute("chapterContent", fictionChapterContentMapper.selectById(fictionChapters.get(0).getId()));
//
//        Fiction fiction = fictionService.getById(fictionId);
//        model.addAttribute("type", fiction.getType());
//        model.addAttribute("bookName", fiction.getBookName());
//        model.addAttribute("chapterTitle", !fictionChapters.isEmpty() ? fictionChapters.get(0).getTitle() : "");
//
//        return "fictionContent";
//    }

    /**
     * 小说章节详情
     *
     * @param fictionId 小说id
     * @param chapterId 章节id
     * @param isNext    0:当前章节 1:下一章 2:上一章
     */
    @GetMapping("/selContentById/{fictionId}/{chapterId}/{isNext}")
    @ResponseBody
    public FictionChapterContent selContentById(@PathVariable(value = "fictionId") long fictionId,
                                                @PathVariable(value = "chapterId") long chapterId,
                                                @PathVariable(value = "isNext", required = false) int isNext
    ) {

//        传入当前id 获取上一章或下一章内容
        LambdaQueryWrapper<FictionChapterContent> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FictionChapterContent::getFictionId, fictionId);
        if (isNext > 0) {
            if (isNext == 1) {
                queryWrapper.orderByAsc(FictionChapterContent::getId);
                queryWrapper.gt(FictionChapterContent::getId, chapterId);
            } else {
                queryWrapper.orderByDesc(FictionChapterContent::getId);
                queryWrapper.lt(FictionChapterContent::getId, chapterId);
            }
        } else {
            queryWrapper.eq(FictionChapterContent::getId, chapterId);
        }
        queryWrapper.last("limit 1");
        FictionChapterContent chapterContent = fictionChapterContentMapper.selectOne(queryWrapper);

        LambdaUpdateWrapper<Fiction> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Fiction::getId, fictionId).set(Fiction::getLastRead, chapterContent.getId());
        fictionService.update(updateWrapper);

        return chapterContent;

//        LambdaUpdateWrapper<Fiction> updateWrapper = new LambdaUpdateWrapper<>();
//        updateWrapper.eq(Fiction::getId, fictionId).set(Fiction::getLastRead, chapterId);
//        fictionService.update(updateWrapper);
//        return fictionChapterContentMapper.selectById(chapterId);
    }

//    /**
//     * 小说章节详情
//     */
//    @PostMapping("/detailFiction/fictionId")
//    @ResponseBody
//    public Fiction detailFiction(@RequestBody Fiction fiction) {
//        return fictionService.detailfiction(fiction);
//    }


    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseBody
    public AjaxResult fileUpload(@RequestParam("file") MultipartFile file) {
        return fictionService.upload(file);
    }

    @PostMapping("/uploads")
    public AjaxResult uploads(@RequestParam("files") MultipartFile[] files) {
        return fictionService.uploads(files);
    }

    @GetMapping("/download/{id}")
    @ResponseBody
    public ResponseEntity<Object> downloadFile(@PathVariable(name = "id") String id) throws IOException {
        Fiction fiction = fictionService.getById(id);
        File file = new File(fiction.getRealPath());
        InputStreamResource resource = new InputStreamResource(Files.newInputStream(file.toPath()));
        HttpHeaders headers = new HttpHeaders();
        String fileName = fiction.getBookName();
        try {
            fileName = URLEncoder.encode(fiction.getBookName(), StandardCharsets.UTF_8.toString());
        } catch (UnsupportedEncodingException ignored) {
        }
        headers.add("Content-Disposition", String.format("attachment;filename=\"%s", fileName));
        headers.add("Cache-Control", "no-cache,no-store,must-revalidate");
        headers.add("Pragma", "no-cache");
        headers.add("Expires", "0");

        return ResponseEntity.ok()
                .headers(headers)
                .contentLength(file.length())
                .contentType(MediaType.parseMediaType("application/txt"))
                .body(resource);
    }

}
