package com.ramostear.model.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ramostear.model.user.domain.User;

/**
 * @author Mi
 * @description 针对表【user(用户表)】的数据库操作Mapper
 * @createDate 2024-09-15 21:46:17
 * @Entity com.ramostear.model.user.domain.User
 */
public interface UserMapper extends BaseMapper<User> {


    // 校验密码
//    boolean matchesPassword(String password);
}




