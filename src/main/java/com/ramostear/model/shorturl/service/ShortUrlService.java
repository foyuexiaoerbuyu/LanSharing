package com.ramostear.model.shorturl.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ramostear.model.shorturl.domain.ShortUrl;
import com.ramostear.util.AjaxResult;

/**
 * @author Mi
 * @description 针对表【short_url】的数据库操作Service
 * @createDate 2024-05-27 18:13:41
 */
public interface ShortUrlService extends IService<ShortUrl> {

    AjaxResult generateShortUrl(String originalUrl);

    AjaxResult getOriginalUrl(String shortCode);
}
