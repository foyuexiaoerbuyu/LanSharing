package com.ramostear.model.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ramostear.model.user.domain.User;
import com.ramostear.model.user.dto.DtoUpdatePwd;

/**
 * @author Mi
 * @description 针对表【user(用户表)】的数据库操作Service
 * @createDate 2024-09-15 21:46:17
 */
public interface UserService extends IService<User> {

    /**
     * 添加用户
     */
    Boolean addUser(User user);

    /**
     * 删除用户
     */
    Boolean delUser(User user);

    /**
     * 检查密码
     */
    Boolean checkUser(User user);

    /**
     * 更新密码
     */
    Boolean updatePwd(DtoUpdatePwd dtoUpdatePwd);
}
