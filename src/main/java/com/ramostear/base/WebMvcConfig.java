package com.ramostear.base;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @className: WebMvcConfig
 * @description:webMvc配置
 * @author: sh.Liu
 * @date: 2022-01-13 09:51
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

//    @Override
//    public void addInterceptors(InterceptorRegistry registry) {
//        //拦截
//        registry.addInterceptor(new TokenInterceptor())
//                .addPathPatterns("/**")
//                .excludePathPatterns("/login");
//    }

    @Value("${file.upload.root.dir.img-bed-prefix}")
    String imgBedPrefix;
    @Value("${file.upload.root.dir.img-bed-path}")
    String imgBedPath;

    @Value("${file.upload.root.dir.music-prefix}")
    String musicPrefix;
    @Value("${file.upload.root.dir.media-prefix}")
    String mediaPrefix;
    @Value("${file.upload.root.dir.qrcode-prefix}")
    String qrcodePrefix;
    @Value("${file.upload.root.dir.musics-path}")
    String musicsPath;
    @Value("${file.upload.root.dir.media-path}")
    String mediaPath;
    @Value("${file.upload.root.dir.qrcode-path}")
    String qrcodePath;
    @Autowired
    private TokenCheckInterceptor tokenCheckInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // todo 2024年10月18日 10:05:19 这里需要解开
        //定义拦截对象
        registry.addInterceptor(tokenCheckInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/login")
                .excludePathPatterns("/testMethod/**") // 不拦截测试方法路径
                .excludePathPatterns(imgBedPrefix + "**") // 不拦截图床路径
                .excludePathPatterns("/imgBed/**") // 不拦截图床路径
                .excludePathPatterns("/crash/**") // 不拦截crash路径
                .excludePathPatterns("/socket/**") // 不拦截socket路径
                .excludePathPatterns("/tmpNotepad/**") // 不拦noteBook记事本床路径
                .excludePathPatterns("/share/add/**") // 不拦分享添加接口
                .excludePathPatterns("/share/adds/**") // 不拦分享添加接口
                .excludePathPatterns("/api/qrcode/**") // 不拦二维码接口
//                .excludePathPatterns("/shareFile/**") // 不拦截图床路径
                .excludePathPatterns(musicPrefix + "**") // 不拦截音乐路径
                .excludePathPatterns(mediaPrefix + "**") // 不拦截媒体文件路径
                .excludePathPatterns(qrcodePrefix + "**") // 不拦截二维码文件路径
                .excludePathPatterns("/**/static/**") // 排除CSS和JS文件
                .excludePathPatterns("/**/love/**") //表白html http://192.168.1.5:8088/love/021/index.html
                .excludePathPatterns("/**/webjars/**", "/**/swagger/**", "/**/swagger-resources/**")// 排除swagger
                .excludePathPatterns("/**/*.html"); // 不拦截所有页面;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("swagger-ui.html").addResourceLocations("classpath:/META-INF/resources/");
        registry.addResourceHandler("/webjars/**").addResourceLocations("classpath:/META-INF/resources/webjars/");
        registry.addResourceHandler("doc.html").addResourceLocations("classpath:/META-INF/resources/");
        registry.addResourceHandler("/**").addResourceLocations("classpath:/static/");
        registry.addResourceHandler("/static/**").addResourceLocations("classpath:/static/");
        registry.addResourceHandler(imgBedPrefix + "**").addResourceLocations("file:" + imgBedPath);
        registry.addResourceHandler(musicPrefix + "**").addResourceLocations("file:" + musicsPath);
        registry.addResourceHandler(mediaPrefix + "**").addResourceLocations("file:" + mediaPath);
        registry.addResourceHandler( qrcodePrefix+"**").addResourceLocations("file:" + qrcodePath);
    }
}
