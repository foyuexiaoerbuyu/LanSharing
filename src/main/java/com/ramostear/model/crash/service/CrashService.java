package com.ramostear.model.crash.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ramostear.model.crash.domain.Crash;
import com.ramostear.util.AjaxResult;

import java.util.List;

/**
 * @author Mi
 * @description 针对表【crash】的数据库操作Service
 * @createDate 2023-12-29 22:30:05
 */
public interface CrashService extends IService<Crash> {
    List<Crash> pageList(int userId);

    List<Crash> selList(String userId);

    AjaxResult addCrash(Crash crash);

    AjaxResult updateCrash(Crash crash);

    Crash detailCrash(Crash id);

    AjaxResult delCrash(Integer id);

}
