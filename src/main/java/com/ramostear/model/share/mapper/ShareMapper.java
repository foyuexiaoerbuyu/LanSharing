package com.ramostear.model.share.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ramostear.model.share.domain.Share;
import org.apache.ibatis.annotations.Select;


/**
* @author Mi
* @description 针对表【share】的数据库操作Mapper
* @createDate 2024-01-13 11:17:12
* @Entity com.ramostear.model.share.domain.Share
*/
public interface ShareMapper extends BaseMapper<Share> {

    @Select("SELECT * FROM `share` WHERE del_flag ='2' ORDER BY del_time DESC ,update_time desc LIMIT 1")
    Share selLatelyDelShare();

}
