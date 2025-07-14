package com.ramostear.model.fiction.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ramostear.model.fiction.domain.FictionCategories;
import com.ramostear.model.fiction.service.FictionCategoriesService;
import com.ramostear.model.fiction.mapper.FictionCategoriesMapper;
import org.springframework.stereotype.Service;

/**
* @author Mi
* @description 针对表【fiction_categories】的数据库操作Service实现
* @createDate 2024-03-03 11:31:30
*/
@Service
public class FictionCategoriesServiceImpl extends ServiceImpl<FictionCategoriesMapper, FictionCategories>
implements FictionCategoriesService {

}
