package com.zhanyan.thumb.service;

import com.zhanyan.thumb.model.entity.Blog;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhanyan.thumb.model.vo.BlogVO;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

/**
* @author xiaoh
* @description 针对表【blog】的数据库操作Service
* @createDate 2025-12-08 14:50:31
*/
public interface BlogService extends IService<Blog> {

    BlogVO getBlogVOById(long blogId, HttpServletRequest request);

    List<BlogVO> getBlogVOList(List<Blog> blogList, HttpServletRequest request);
}
