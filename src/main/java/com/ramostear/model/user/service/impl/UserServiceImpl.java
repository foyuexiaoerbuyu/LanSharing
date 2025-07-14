package com.ramostear.model.user.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ramostear.model.user.domain.User;
import com.ramostear.model.user.dto.DtoUpdatePwd;
import com.ramostear.model.user.mapper.UserMapper;
import com.ramostear.model.user.service.UserService;
import org.springframework.stereotype.Service;

/**
 * @author Mi
 * @description 针对表【user(用户表)】的数据库操作Service实现
 * @createDate 2024-09-15 21:46:17
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public Boolean addUser(User user) {
        LambdaQueryWrapper<User> lambdaQuery = new LambdaQueryWrapper<>();
        if (getOne(lambdaQuery.eq(User::getName, user.getName())) != null) {
            return false;
        }
        user.setPwd(BCrypt.hashpw(user.getPwd()));
        return this.save(user);
    }

    @Override
    public Boolean delUser(User user) {
        if (checkUser(user)) {
            return removeById(user);
        }
        return false;
    }

    @Override
    public Boolean checkUser(User user) {
        LambdaQueryWrapper<User> lambdaQuery = new LambdaQueryWrapper<>();
        User one = getOne(lambdaQuery.eq(User::getName, user.getName()));
        if (one == null) {
            return false;
        }
        return BCrypt.checkpw(user.getPwd(), one.getPwd());
    }

    @Override
    public Boolean updatePwd(DtoUpdatePwd dtoUpdatePwd) {
        LambdaQueryWrapper<User> lambdaQuery = new LambdaQueryWrapper<>();
        User user = getOne(lambdaQuery.eq(User::getName, dtoUpdatePwd.getUsername()));
        if (user == null) {
            //用户不存在
            return false;
        }
        if (!BCrypt.checkpw(dtoUpdatePwd.getOldPwd(), user.getPwd())) {
            //解密失败
            return false;
        }
        //更新用户
        user.setPwd(BCrypt.hashpw(dtoUpdatePwd.getNewPwd()));
        LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(User::getName, user.getName());
        updateWrapper.eq(User::getPwd, BCrypt.hashpw(dtoUpdatePwd.getOldPwd()));
        updateWrapper.set(User::getPwd, BCrypt.hashpw(dtoUpdatePwd.getNewPwd()));
        return update(updateWrapper);
    }
}




