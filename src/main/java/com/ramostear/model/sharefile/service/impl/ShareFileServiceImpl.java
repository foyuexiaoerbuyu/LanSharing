package com.ramostear.model.sharefile.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ramostear.model.sharefile.domain.ShareFile;
import com.ramostear.model.sharefile.service.ShareFileService;
import com.ramostear.model.sharefile.mapper.ShareFileMapper;
import org.springframework.stereotype.Service;

/**
* @author Mi
* @description 针对表【share_file】的数据库操作Service实现
* @createDate 2024-04-24 07:26:43
*/
@Service
public class ShareFileServiceImpl extends ServiceImpl<ShareFileMapper, ShareFile>
implements ShareFileService{

}
