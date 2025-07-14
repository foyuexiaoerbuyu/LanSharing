package com.ramostear.model.zhihu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ramostear.model.zhihu.domain.Zhihu;
import com.ramostear.util.AjaxResult;
import org.apache.ibatis.annotations.Param;

import java.util.List;


/**
 * @author Mi
 * @description 针对表【zhihu】的数据库操作Service
 * @createDate 2024-02-04 12:46:17
 */
public interface ZhihuService extends IService<Zhihu> {


    List<Zhihu> selectRandom(@Param("num") int num);

    /**
     * 爬取知乎链接
     */
    AjaxResult crawling(String url, String tag);
}
