package com.ramostear.model.crash.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ramostear.base.Constant;
import com.ramostear.model.crash.domain.Crash;
import com.ramostear.model.crash.mapper.CrashMapper;
import com.ramostear.model.crash.service.CrashService;
import com.ramostear.util.AjaxResult;
import org.apache.commons.io.FileUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * @author Mi
 * @description 针对表【crash】的数据库操作Service实现
 * @createDate 2023-12-29 22:30:05
 */
@Service
public class CrashServiceImpl extends ServiceImpl<CrashMapper, Crash>
        implements CrashService {

    @Resource
    private CrashMapper crashMapper;

    @Override
    public List<Crash> pageList(int userId) {
        return null;
    }

    @Override
    public List<Crash> selList(String userId) {
        LambdaQueryWrapper<Crash> queryWrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            queryWrapper.eq(Crash::getUserId, userId);
        }
        queryWrapper.orderByDesc(Crash::getUpdateTime);
        queryWrapper.eq(Crash::getDel_flag, Constant.DEL_FLAG_UN_DELETE);
        return crashMapper.selectList(queryWrapper);
    }

    @Override
    public AjaxResult addCrash(Crash crash) {
        return this.save(crash) ? AjaxResult.success("保存成功") : AjaxResult.error("保存失败");
    }

    @Override
    public AjaxResult updateCrash(Crash crash) {
        return this.save(crash) ? AjaxResult.success("更新成功") : AjaxResult.error("更新失败");
    }

    @Override
    public Crash detailCrash(Crash crash) {
        if (crash.getType() == 1) {
            try {
                FileUtils.delete(new File(crash.getFilePath()));
            } catch (IOException e) {
            }
        }
        LambdaQueryWrapper<Crash> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Crash::getId, crash.getId()).eq(Crash::getUserId, crash.getUserId())
                .eq(Crash::getDel_flag, Constant.DEL_FLAG_UN_DELETE);
        return crashMapper.selectOne(queryWrapper);
    }

    @Override
    public AjaxResult delCrash(Integer id) {
        return removeById(id) ? AjaxResult.success("删除成功") : AjaxResult.error("删除失败");
    }

}
