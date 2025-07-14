package com.ramostear.model.share.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ramostear.model.share.domain.Share;
import org.apache.ibatis.annotations.Select;

import java.util.List;


/**
* @author Mi
* @description 针对表【share】的数据库操作Service
* @createDate 2024-01-13 11:17:12
*/
public interface ShareService extends IService<Share> {

    List<Share> getAllItems();
}
