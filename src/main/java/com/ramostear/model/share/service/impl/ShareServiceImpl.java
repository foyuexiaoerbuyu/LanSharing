package com.ramostear.model.share.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ramostear.base.Constant;
import com.ramostear.model.share.domain.Share;
import com.ramostear.model.share.mapper.ShareMapper;
import com.ramostear.model.share.service.ShareService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author Mi
 * @description 针对表【share】的数据库操作Service实现
 * @createDate 2024-01-13 11:17:12
 */
@Service
public class ShareServiceImpl extends ServiceImpl<ShareMapper, Share>
        implements ShareService {

    @Override
    public List<Share> getAllItems() {
        LambdaQueryWrapper<Share> query = new LambdaQueryWrapper<>();
        query.eq(Share::getDelFlag, Constant.DEL_FLAG_UN_DELETE);
        query.orderByDesc(Share::getUpdateTime);
        return this.list(query);
    }
}
