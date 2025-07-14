package com.ramostear.model.crash.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ramostear.model.crash.domain.Crash;
import org.apache.ibatis.annotations.Mapper;


/**
 * @author Mi
 * @description 针对表【Crash】的数据库操作Mapper
 * @createDate 2023-12-29 22:30:05
 * @Entity com.ramostear.model.crash.domain.Crash
 */
@Mapper
public interface CrashMapper extends BaseMapper<Crash> {

}
