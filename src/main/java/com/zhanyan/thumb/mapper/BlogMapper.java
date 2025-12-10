package com.zhanyan.thumb.mapper;

import com.zhanyan.thumb.model.entity.Blog;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

/**
* @author xiaoh
* @description 针对表【blog】的数据库操作Mapper
* @createDate 2025-12-08 14:50:31
* @Entity com.zhanyan.thumb.model.entity.Blog
*/
public interface BlogMapper extends BaseMapper<Blog> {

    void batchUpdateThumbCount(@Param("countMap") Map<Long, Long> countMap);
}




