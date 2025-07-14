package com.ramostear.model.music;

import com.ramostear.model.music.domain.MusicTag;
import com.ramostear.model.music.domain.dto.SearchMusicDTO;
import com.ramostear.model.music.service.MusicService;
import com.ramostear.model.music.service.MusicTagService;
import com.ramostear.util.AjaxResult;
import io.swagger.annotations.Api;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import java.util.List;

@Api(tags = "音乐")
@Controller
@RequestMapping("/musics")
public class MusicController {

    @Resource
    MusicService musicService;
    @Resource
    MusicTagService musicTagService;

    @GetMapping
    public ModelAndView musics() {
        return new ModelAndView("musics");
    }

    @PostMapping("/upload")
    @ResponseBody
    public AjaxResult uploadMusicFile(@RequestParam(value = "files[]", required = false) MultipartFile[] files,
                                      @RequestParam("tagName") String tagName,
                                      @RequestParam("tagId") Long tagId) {
        return musicService.uploadMusicFile(files, tagName, tagId);
    }

    @PostMapping("/addTag/{tagName}")
    @ResponseBody
    public AjaxResult addTag(@PathVariable("tagName") String tagName) {
        return musicTagService.addTag(tagName);
    }

    @GetMapping("/getMusicTags")
    @ResponseBody
    public List<MusicTag> getAllMusicTags() {
        return musicTagService.list();
    }

    @GetMapping("/searchMusics")
    @ResponseBody
    public AjaxResult searchMusics(SearchMusicDTO searchMusicDTO) {
//        List<Music> list = musicService.list();
//        List<String> strings = Arrays.asList("mp3", "m4a", "aac", "mp4", "ogg");
//        for (Music music : list) {
//            for (String suff : strings) {
//                if (music.getUrl().endsWith(suff)) {
//                    String result = music.getUrl().substring(0, music.getUrl().length() - 3) + "."+suff;
//                    music.setUrl(result);
//                    String result1 = music.getRealPath().substring(0, music.getRealPath().length() - 3) + "."+suff;
//                    music.setRealPath(result1);
//                }
//            }
//            String suff="flac";
//            if (music.getUrl().endsWith(suff)) {
//                String result = music.getUrl().substring(0, music.getUrl().length() - 3) + "."+suff;
//                music.setUrl(result);
//                String result1 = music.getRealPath().substring(0, music.getRealPath().length() - 3) + "."+suff;
//                music.setRealPath(result1);
//            }
//            musicService.updateById(music);
//        }
        return AjaxResult.success(musicService.searchMusics(searchMusicDTO));
    }

    @GetMapping("/getMusicsByTag")
    @ResponseBody
    public AjaxResult getAllMusics(@RequestParam(value = "tagName") String tagName) {
        return AjaxResult.success(musicService.selListByTag(tagName));
    }

    /**
     * 开始分类
     */
    @GetMapping("/startClassify")
    @ResponseBody
    public AjaxResult startClassify() {
        return musicService.startClassify();
    }
}
