package com.ramostear.controller;

import com.ramostear.base.TokenCheckInterceptor;
import com.ramostear.model.user.domain.User;
import com.ramostear.model.user.service.UserService;
import com.ramostear.util.AjaxResult;
import com.ramostear.util.GsonUtils;
import com.ramostear.util.JwtUtils;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Date;
import java.util.HashMap;

@Api(tags = "登录控制层")
@Controller
@Slf4j
public class LoginController {

    @Resource
    private UserService userService;

    @GetMapping("/login")
    public String showLoginPage() {
        log.info(GsonUtils.toJson(init()));
        return "login"; // This returns the login.html page
    }


    public AjaxResult init() {
        User user = new User();
        user.setName("admin");
        user.setPwd("aptx4869");
        user.setCreateDate(new Date());
        user.setUpdateDate(new Date());
        return userService.addUser(user) ? AjaxResult.error() : AjaxResult.success();
    }

    @PostMapping("/login")
    @ResponseBody
    public AjaxResult login(HttpServletRequest request, HttpServletResponse response, @RequestBody LoginForm userInfo) {
        User user = new User();
        user.setName(userInfo.getUsername());
        user.setPwd(userInfo.getPassword());
        if (!userService.checkUser(user)) {
            return AjaxResult.error("用户不存在或信息错误");
        }
        HashMap<String, Object> claims = new HashMap<>();
        claims.put(TokenCheckInterceptor.TOKEN_KEY_USER_INFO, GsonUtils.toJson(userInfo));
        String token = JwtUtils.generateJwt(claims);
        log.info(JwtUtils.parseJWT(token).get(TokenCheckInterceptor.TOKEN_KEY_USER_INFO) + " ---------- " + GsonUtils.toJson(JwtUtils.parseJWT(token)));
        log.info("jwt = " + token);
        response.addCookie(new Cookie("token", token));
        response.setHeader("token", token);

        // 获取原始请求URL
        String originalUrl = (String) request.getSession().getAttribute("originalUrl");
        if (originalUrl != null) {
            request.getSession().removeAttribute("originalUrl");
        } else {
            originalUrl = "/";
        }

        return AjaxResult.success("登录成功", new VoLogin(token, originalUrl)); // 默认返回首页
    }

//
//    @PostMapping("/checkPassword") // 定义表单提交的路径
//    @ResponseBody
//    public AjaxResult checkPassword(HttpServletRequest request, HttpServletResponse response,
//                                    @RequestParam("id") String id,
//                                    @RequestParam("name") String name,
//                                    @RequestParam("type") String type) {
//        try {
//            if (!id.equals("42@qq.com")) {
////                response.sendRedirect("/login");
//                return AjaxResult.error("密码错误");
//            }
//            log.info("id = " + id + ", name = " + name + ", type = " + type);
//            HashMap<String, Object> claims = new HashMap<>();
//            claims.put("id", id);
////        claims.put("username", "test001");
//            String token = JwtUtils.generateJwt(claims);
//            log.info(JwtUtils.parseJWT(token).get("username") + " ---------- " + GsonUtils.toJson(JwtUtils.parseJWT(token)));
//            log.info("jwt = " + token);
//            response.addCookie(new Cookie("token", token));
////            response.setHeader("token",token);
//            if (SpringbootUtils.isBrowserRequest(request)) {
//                response.sendRedirect("/shareFile/index");
//            }
//            return AjaxResult.success(null, token); // 返回响应结果
//        } catch (IOException e) {
//            log.error(e.getLocalizedMessage());
//            return AjaxResult.error(SpringbootUtils.isBrowserRequest(request) ? "重定向异常: " : "密码错误" + e.getMessage()); // 返回响应结果
//        }
//    }

    /*登陆表单 必须有get set方法*/
    static class LoginForm {
        private String username;
        private String password;

        // Getters and setters
        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }

    /*登陆成功响应 必须有get set方法*/
    static class VoLogin {
        private String token;
        private String originalUrl;

        public VoLogin(String token, String originalUrl) {
            this.token = token;
            this.originalUrl = originalUrl;
        }

        public String getToken() {
            return token;
        }

        public void setToken(String token) {
            this.token = token;
        }

        public String getOriginalUrl() {
            return originalUrl;
        }

        public void setOriginalUrl(String originalUrl) {
            this.originalUrl = originalUrl;
        }
    }
}
