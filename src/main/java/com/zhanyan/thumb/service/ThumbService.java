package com.zhanyan.thumb.service;

import com.zhanyan.thumb.model.dto.DoThumbRequest;
import com.zhanyan.thumb.model.entity.Thumb;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletRequest;

/**
* @author xiaoh
* @description 针对表【thumb】的数据库操作Service
* @createDate 2025-12-08 14:50:25
*/
public interface ThumbService extends IService<Thumb> {

    /**
     * 点赞
     * @param doThumbRequest
     * @param request
     * @return {@link Boolean }
     */
    Boolean doThumb(DoThumbRequest doThumbRequest, HttpServletRequest request);

    /**
     * 取消点赞
     * @param doThumbRequest
     * @param request
     * @return {@link Boolean }
     */
    Boolean undoThumb(DoThumbRequest doThumbRequest, HttpServletRequest request);

    /**
     * 判断当前用户是否点赞（redis缓存）
     * @param blogId 博客id
     * @param userId 用户id
     * @return {@link Boolean }
     */
    Boolean hasThumb(Long blogId, Long userId);
}
