package com.ramostear.model.zhihu.service.impl;

import cn.hutool.http.HttpUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ramostear.model.zhihu.domain.Zhihu;
import com.ramostear.model.zhihu.mapper.ZhihuMapper;
import com.ramostear.model.zhihu.service.ZhihuService;
import com.ramostear.util.AjaxResult;
import com.ramostear.util.FileUtil;
import com.ramostear.util.StringUtil;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Mi
 * @description 针对表【zhihu】的数据库操作Service实现
 * @createDate 2024-02-04 12:46:17
 */
@Service
public class ZhihuServiceImpl extends ServiceImpl<ZhihuMapper, Zhihu> implements ZhihuService {
    @Value("${file.upload.root.dir.zhihu-path}")
    String zhiHuPath;

    @Resource
    ZhihuMapper zhihuMapper;

    @Override
    public List<Zhihu> selectRandom(int num) {
        return baseMapper.selectRandom(num);
    }

    @Override
    public AjaxResult crawling(String url, String tag) {
        String oldUrl = url;
        url = url.substring(url.indexOf("https://www"));
        String title = null;
        if (url.contains("知乎")) {
            title = url.replace(" ", "").substring(0, url.lastIndexOf("-知乎"));
        }
        if (StringUtil.isEmpty(tag) || StringUtil.isEmpty(url)) {
            return AjaxResult.error("url 和 tag 参数不能为空");
        }
        Map<String, String> headers = new HashMap<>();
        String userAgent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36";
        headers.put("Cookie", "SESSIONID=SX2yLBahd8dfHGkhh7TZkGt9VQFPfauLTjxHp9DU2KG; JOID=VlsXBk95A0tsXAwSPXqEEmyeGbwjDk0-CxZYdGtKYCUxEj1eBX2jGAtbChQ7j_L-rdhjLwqZo2jNECKw6HZGrbc=; osd=W18cB0x0B0BtXwEWNnuHH2iVGL8uCkY_CBtcf2pJbSE6Ez5TAXaiGwZfARU4gvb1rNtuKwGYoGXJGyOz5XJNrLQ=; _zap=79d70769-1e99-4078-8fff-f5730cd01b91; d_c0=AOBfEcMUqRiPTqL1X1Q7Y_ngLwaQZnqWucQ=|1716443701; __snaker__id=N4c6IV4BiVDcdk5U; gdxidpyhxdE=REvhb0rwjBqq4ncix6tSsKBMHjRysJqiHGpkxKmLAEXCe0pb6dr1n3V%2FxeUduLbiREc6R5uQYsapUHUKI%2BXToDz%2FWdG7om8wm6vEaeDLJQWNBASW0kuvk3X7%2BYzIKHGXzJJ%2F%5CsPw%2BsmwsUduzvH4cC%5C84a3Sxkzpx1JeQVJ%2F8R5jiJB0%3A1716444602404; captcha_session_v2=2|1:0|10:1716443703|18:captcha_session_v2|88:VzZlZjd4S0tMOFpmOUNVbFhHSFFlWEh4TE1WRWhsZ0NNM2F1TnMyRnRlYkRGamxhL2JRWkc4NlJzL0xpK01RRw==|09e6417fa77904f25e4ef26740f5dca214e27a24f33f92f53f89416e2956c042; captcha_ticket_v2=2|1:0|10:1716443707|17:captcha_ticket_v2|728:eyJ2YWxpZGF0ZSI6IkNOMzFfLjBQRWdLRUNXd3Y5R1NoaEt0VjZQVk9pNnNFSWZKOFYqcmpFNGtCRkZWZVVqcmNNQTJUZXU0eEJacC5QQkd3NlIzQTgqckw5djFxTi5SUSo4OVpPKnZrVTFRKnlJUGNTMXZwejZqeXM5amRoX2t6YmxSS2JUaU5BVktBMHhFMlozd2twazhNd25wZ2JTSnVEUlU5OGNXbldSeTlQMyppeE96S2JlQTZCLnIyRUM1WDJKZmV0aUhGZXEyemdZWV9yZlh6M0NfMHRvbTJPUG1DcVg4WE5LcWNNVGRyekVLY1NwamdpRHZ0eWNHYnl2QzNLTDlMcWtIVXFxdGFROHBvQ3pJMXdFbDk5RjhTR01HRV9SSHFZVmRMTWFZMDFOSFZNcGZ1ZmtwM1d4MDRzMHVYOGZOV1lwbkRPY3NtRVhHbWYxOFNOb0V5aHRqTFQwdDNMRU5FSktxVFFHcm9kV3QqVExEYkE4V2plZCouWnNZKloxTGxDd0dSWGZITHRZZ00yY2RQOXJwU01TY0gxV3EyKjluKnFFcWxlSTl4by5JZW14MWY0Y2hSM2w5YmtmT3VYKm5FZ3NpV2ZjRUwweXgyaXlKZ3pWRElBOG0zdjJJSlFUVkp2bHRpa0thYi5MMzBGdWtJcWtjd1J1UnVvLkc0eTlMUVZxRFNEdmptVGlwcm1fKnBwdWc3N192X2lfMSJ9|0cbb86fdb526c23bb7bd711240bc1a4a9f48652ae52d5163dab23201634b30a0; q_c1=44d7325fc8854b1abffd2a48d39047a2|1716443708000|1716443708000; z_c0=2|1:0|10:1716443863|4:z_c0|92:Mi4xdS1EUUlnQUFBQUFBNEY4Und4U3BHQ1lBQUFCZ0FsVk5QQ2c4WndEUmFKcjBuQlNhMFlWejhmQ2FVUkdYTEozekxR|f11c03b56751222acdae796bc5f9a01ffdf95735422c1086c19f45f602cfb291; __zse_ck=001_vX34YmQard2=gvtqo1OGQeuYfICu+CQCqhTNrdFAFVmOHk=jzDhek/M/NZrSj1McpFk+BxlLx+FfYC0IVY88vPI2jefLDzsY1ZPvwFg6Qrie55QvNegUpKPJfh22NHNu; _xsrf=7cdee780-c89c-49a5-b38b-9d097169790f; Hm_lvt_98beee57fd2ef70ccdd5ca52b9740c49=1716443701,1716511278,1716769134,1716856028; tst=r; SESSIONID=pOrfJSgQ3doZO1K9f6PkWvhcewGeWu8iqmD0ESZ7izC; JOID=WlwUAkOnGoHWRA2MGKyW19WJECkJ21DzuQ5S7kmUcuuMAjzLJIC73blIBIkRL9GZ-AsNRj5yakYdk8mN2wDJgzY=; osd=VFoWC06pHIPfSQOKGqWb2dOLGSQH3VL6tABU7ECZfO2OCzHFIoKy0LdOBoAcIdeb8QYDQDx7Z0gbkcCA1QbLijs=; Hm_lpvt_98beee57fd2ef70ccdd5ca52b9740c49=1716889088; BEC=dcf48dc6658a759143059988141e93bc; KLBRSID=fe78dd346df712f9c4f126150949b853|1716889101|1716875945");
        Document body = null;
        try {
            body = Jsoup.connect(url)
                    .userAgent(userAgent) // 设置User-Agent头
                    .headers(headers)
                    .get();
        } catch (IOException e) {
            return AjaxResult.error("保存失败:" + url);
        }
//        Element body = Jsoup.parse(HttpUtil.get(url)).body();
//        try {
//            HttpUtil.download(url, new FileOutputStream("D:\\test.html"), true);
//        } catch (FileNotFoundException e) {
//            throw new RuntimeException(e);
//        }

        body.getElementsByTag("style").remove();
        body.getElementsByClass("ContentItem-meta").remove();
        // 查找所有的img标签
        Elements imgTags = body.select("img");
        // 遍历每个img标签并提取链接
        for (Element imgTag : imgTags) {
            String imageUrl = imgTag.attr("src");
            if (imageUrl.contains("<svg xmlns='")) continue;
            if (imageUrl.contains("?source")) {
                imageUrl = imageUrl.substring(0, imageUrl.indexOf("?source"));
            }
            try {
                HttpUtil.download(imageUrl, Files.newOutputStream(Paths.get(zhiHuPath + imageUrl.substring(imageUrl.lastIndexOf("/") + 1))), true);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        Elements RichContent_inner = body.getElementsByClass("RichContent-inner");
        title = StringUtil.defVal(title, body.getElementsByClass("QuestionHeader-title").text());
        oldUrl = oldUrl.replace(" ", "").replace("\n", "").replace("-知乎", "-");
        if (oldUrl.contains("-")) {
            String[] split = oldUrl.split("-");
            if (split.length == 3) {
                oldUrl = "标题:" + split[0] + "<br/>作者:" + split[1] + "<br/>原链接:" + split[2];
            }
        } else {
            oldUrl = "<br/>原始链接:<br/>" + oldUrl;
        }
        String content = "<style>\n" +
                "/*将img标签的最大宽度设置为300px*/\n" +
                "img{max-width:645px;height:auto;/*保持图片高度自适应*/}\n" +
                ".ContentItem-meta{display:none}\n" +
                ".ContentItem-actions{display:none}\n" +
                ".RichContent-inner{max-width:645px;}\n" +
                "</style>\n" + "<h2>" + title + "</h2>" + RichContent_inner.toString() + oldUrl
                .replace("src=\"data:image/svg+xml;utf8,<svg xmlns=", "style=\"display:none\" src=\"data:image/svg+xml;utf8,<svg xmlns=")
                .replace("<noscript>", "")
                .replace("</noscript>", "")
                .replace("<figure data-size=\"normal\">", "")
                .replace("</figure>", "");
        System.out.println(content);

        System.out.println("标题: " + title);
        String fileName = FileUtil.clearFileName(title) + "_" + System.currentTimeMillis() + ".html";
        String fileDir = zhiHuPath + "/" + tag + "/";
        String realPath = fileDir + fileName;

        Zhihu zhihu = new Zhihu();
        zhihu.setTitle(title);
        zhihu.setContent(content);
        zhihu.setFileName(fileName);
        zhihu.setTag(tag);
        zhihu.setPrimitiveLink(url);
        zhihu.setRealPath(realPath);

        try {
            FileUtil.createDirEx(fileDir);
            FileUtil.writeFile(realPath, content);
            save(zhihu);
        } catch (IOException e) {
            return AjaxResult.error(e.getMessage());
        }
        return AjaxResult.success();
    }
}
