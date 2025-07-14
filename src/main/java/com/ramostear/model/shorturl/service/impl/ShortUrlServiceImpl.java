package com.ramostear.model.shorturl.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ramostear.model.shorturl.domain.ShortUrl;
import com.ramostear.model.shorturl.mapper.ShortUrlMapper;
import com.ramostear.model.shorturl.service.ShortUrlService;
import com.ramostear.util.AjaxResult;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.zip.CRC32;

/**
 * @author Mi
 * @description 针对表【short_url】的数据库操作Service实现
 * @createDate 2024-05-27 18:13:41
 */
@Service
public class ShortUrlServiceImpl extends ServiceImpl<ShortUrlMapper, ShortUrl>
        implements ShortUrlService {

    @Resource
    private ShortUrlMapper shortUrlMapper;

    @Override
    public AjaxResult generateShortUrl(String originalUrl) {
        // 实现您的短链接生成算法，这里使用简单的 CRC32 哈希
        CRC32 crc32 = new CRC32();
        crc32.update(originalUrl.getBytes());
        long hashCode = crc32.getValue();
        String shortUrl = Long.toString(hashCode, 32); // 将哈希值转换为32进制字符串作为短链接
        ShortUrl entity = new ShortUrl();
        entity.setShortUrl(shortUrl);
        entity.setOriginalUrl(originalUrl);
        save(entity);
        return AjaxResult.success(entity);
    }

    // 获取原始链接的方法
    @Override
    public AjaxResult getOriginalUrl(String shortCode) {
        // 根据短链接码从数据库中查找对应的原始链接
        ShortUrl shortUrl = shortUrlMapper.selectOne(new QueryWrapper<ShortUrl>().eq("short_url", shortCode));
        if (shortUrl != null) {
            return AjaxResult.success(shortUrl);
        } else {
            return AjaxResult.error();
        }
    }
}




