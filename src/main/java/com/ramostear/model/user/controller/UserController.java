package com.ramostear.model.user.controller;

import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Api(tags = "用户管理")
@RestController
@RequestMapping("/user")
public class UserController {

//    @Resource
//    private UserService userService;
//
//    @PostMapping("/addUser")
//    public AjaxResult addUser(@RequestBody User user) {
//        if (user.getName() == null) {
//            return AjaxResult.error("用户名不能为空");
//        }
//        return userService.addUser(user) ? AjaxResult.success() : AjaxResult.error();
//    }
//
//    @PostMapping("/delUser")
//    public AjaxResult delUser(@RequestBody User user) {
//        return userService.delUser(user) ? AjaxResult.success() : AjaxResult.error();
//    }
//
//    @PostMapping("/checkUser")
//    public AjaxResult checkUser(@RequestBody User user) {
//        return userService.checkUser(user) ? AjaxResult.success() : AjaxResult.error();
//    }

}
