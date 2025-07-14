package com.ramostear.base;

import com.ramostear.util.*;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
@Slf4j
public class TokenCheckInterceptor implements HandlerInterceptor {

    private static final String TOKEN_COOKIE_NAME = "token";
    private static final long TOKEN_REFRESH_THRESHOLD = 86400000*365; // 24*365小时，单位毫秒

    public static final String TOKEN_KEY_USER_INFO = "userInfo";


    //目标资源方法执行前执行。 返回true：放行    返回false：不放行
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        response.setCharacterEncoding("utf-8");
        String token = request.getHeader("token");
        if (StringUtil.isEmpty(token)) {
            Cookie[] cookies = request.getCookies();
            if (cookies != null) {
                for (Cookie cookie : cookies) {
                    if (cookie.getName().equals("token")) {
                        token = cookie.getValue();
                        log.info("cookieVal: " + cookie.getValue());
                        break;
                    }
                }
            }
        }

        try {
            Claims claims = JwtUtils.parseJWT(token);
            log.info("请求参数id: {}  username: {}  all: {}", claims.get("id"), claims.get("username"), GsonUtils.toJson(claims));
            handleTokenRefreshIfNeeded(claims, response);
            return true; // 放行请求
        } catch (ExpiredJwtException e) {
            return handleExpiredToken(request, response);
        } catch (Exception e) {
            log.info("请求头不正确!!!");
            return handleInvalidToken(request, response);
        }

    }

    /**
     * JWT 刷新方法
     * ，处理 token 过期但距离过期时间小于阈值时的刷新操作：
     */
    private void handleTokenRefreshIfNeeded(Claims claims, HttpServletResponse response) throws Exception {
        long timeToExpiration = claims.getExpiration().getTime() - System.currentTimeMillis();
        if (timeToExpiration > 0 && timeToExpiration < TOKEN_REFRESH_THRESHOLD) {
            String refreshedToken = JwtUtils.generateJwt(claims);
//            log.info("{} ---------- {}", claims.get(TokenCheckInterceptor.TOKEN_KEY_USER_INFO), GsonUtils.toJson(JwtUtils.parseJWT(refreshedToken)));
//            log.info("jwt = {}", refreshedToken);
            response.addCookie(new Cookie(TOKEN_COOKIE_NAME, refreshedToken));
        }
    }

    /**
     * 处理过期 Token
     */
    private boolean handleExpiredToken(HttpServletRequest request, HttpServletResponse response) throws IOException {
        log.info("Token 已过期!!");
        saveOriginalRequestUrl(request);
        response.getWriter().write(GsonUtils.toJson(AjaxResult.error("token过期!!!")));
        if (SpringBootUtils.isBrowserRequest(request)) {
            response.sendRedirect("/login");
        }
        return false; // 拦截请求
    }

    /**
     * 处理无效 Token
     */
    private boolean handleInvalidToken(HttpServletRequest request, HttpServletResponse response) throws IOException {
        log.info("请求头不正确!!");
        saveOriginalRequestUrl(request);
        response.getWriter().write(GsonUtils.toJson(AjaxResult.error("token无效!!!")));
        if (SpringBootUtils.isBrowserRequest(request)) {
            response.sendRedirect("/login");
        }
        return false; // 拦截请求
    }

    private void saveOriginalRequestUrl(HttpServletRequest request) {
        String originalUrl = request.getRequestURL().toString();
        if (request.getQueryString() != null) {
            originalUrl += "?" + request.getQueryString();
        }
        request.getSession().setAttribute("originalUrl", originalUrl);
    }


//    //==========下面与登录无关,不用写==============
//    //目标资源方法执行后执行
//    @Override
//    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
//        log.info("postHandle ... ");
//    }
//
//    //视图渲染完毕后执行，最后执行
//    @Override
//    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
//        log.info("afterCompletion .... ");
//    }
}