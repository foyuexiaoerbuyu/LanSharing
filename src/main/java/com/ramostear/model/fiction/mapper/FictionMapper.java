package com.ramostear.model.fiction.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ramostear.model.fiction.domain.Fiction;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;


/**
 * @author Mi
 * @description 针对表【fiction】的数据库操作Mapper
 * @createDate 2023-12-29 22:30:05
 * @Entity com.ramostear.model.fiction.domain.Fiction
 */
@Mapper
public interface FictionMapper extends BaseMapper<Fiction> {

    /*sql注解查询*/
    @Select("SELECT fc.name , fiction.id, book_name, type, last_read, categories, sort, del_flag, update_time, categories_id FROM fiction INNER JOIN fiction_categories as fc ON fiction.categories_id = fc.id ORDER BY fc.sort;")
    List<Fiction> selectList1(@Param("categories") String categories);
}
