package com.ramostear.model.zhihu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ramostear.model.zhihu.domain.Zhihu;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;


/**
 * @author Mi
 * @description 针对表【zhihu】的数据库操作Mapper
 * @createDate 2024-02-04 12:46:17
 * @Entity com.ramostear.model.zhihu.domain.Zhihu
 */
public interface ZhihuMapper extends BaseMapper<Zhihu> {

    /*sql注解查询*/
    @Select("SELECT * FROM zhihu WHERE id >= RAND() * (SELECT MAX(id) FROM zhihu) LIMIT ${num}")
    List<Zhihu> selectRandom(@Param("num") int num);

}
