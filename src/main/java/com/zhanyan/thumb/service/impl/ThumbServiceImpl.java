package com.zhanyan.thumb.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhanyan.thumb.constant.ThumbConstant;
import com.zhanyan.thumb.manager.cache.CacheManager;
import com.zhanyan.thumb.model.dto.DoThumbRequest;
import com.zhanyan.thumb.model.entity.Blog;
import com.zhanyan.thumb.model.entity.Thumb;
import com.zhanyan.thumb.model.entity.User;
import com.zhanyan.thumb.service.BlogService;
import com.zhanyan.thumb.service.ThumbService;
import com.zhanyan.thumb.mapper.ThumbMapper;
import com.zhanyan.thumb.service.UserService;
import com.zhanyan.thumb.util.RedisKeyUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/**
* @author xiaoh
* @description 针对表【thumb】的数据库操作Service实现
* @createDate 2025-12-08 14:50:25
*/
@Service("thumbServiceLocalCache")
@Slf4j
@RequiredArgsConstructor
public class ThumbServiceImpl extends ServiceImpl<ThumbMapper, Thumb>
    implements ThumbService{

    private final UserService userService;

    private final BlogService blogService;

    private final TransactionTemplate transactionTemplate;

    private final RedisTemplate<String, Object> redisTemplate;

    private final CacheManager cacheManager;

    @Override
    public Boolean doThumb(DoThumbRequest doThumbRequest, HttpServletRequest request) {
        if (doThumbRequest == null || doThumbRequest.getBlogId() == null) {
            throw new RuntimeException("参数错误");
        }

        User loginUser = userService.getLoginUser(request);

        synchronized (loginUser.getId().toString().intern()) {
            // 编程式事务
            return transactionTemplate.execute(status -> {
                Long blogId = doThumbRequest.getBlogId();
                // 获取缓存中是否已点赞
                Boolean exists = this.hasThumb(blogId, loginUser.getId());
                if (exists) {
                    throw new RuntimeException("已点赞");
                }

                boolean update = blogService.lambdaUpdate()
                        .eq(Blog::getId, blogId)
                        .setSql("thumbCount = thumbCount + 1")
                        .update();

                Thumb thumb = new Thumb();
                thumb.setUserId(loginUser.getId());
                thumb.setBlogId(blogId);
                // 更新成功后才执行
                boolean success = update && this.save(thumb);

                if (success) {
                    String hashKey = RedisKeyUtil.getUserThumbKey(loginUser.getId());
                    String fieldKey = blogId.toString();
                    Long realThumbId = thumb.getId();
                    // 存入redis缓存
                    redisTemplate.opsForHash().put(hashKey, fieldKey, realThumbId);
                    // 存入本地缓存
                    cacheManager.putIfPresent(hashKey, fieldKey, realThumbId);
                }

                return success;
            });
        }
    }

    @Override
    public Boolean undoThumb(DoThumbRequest doThumbRequest, HttpServletRequest request) {
        if (doThumbRequest == null || doThumbRequest.getBlogId() == null) {
            throw new RuntimeException("参数错误");
        }
        // 获取当前登录用户信息
        User loginUser = userService.getLoginUser(request);

        // 用户锁(同步锁)
        synchronized (loginUser.getId().toString().intern()) {
            // 编程式事务
            return transactionTemplate.execute(status -> {
                Long blogId = doThumbRequest.getBlogId();
                // 获取缓存是否存在点赞记录
                Object thumbObject = cacheManager.get(RedisKeyUtil.getUserThumbKey(loginUser.getId()), blogId.toString());
                if (thumbObject == null) {
                    throw new RuntimeException("未点赞");
                }
                Long thumbId = Long.valueOf(thumbObject.toString());
                boolean update = blogService.lambdaUpdate()
                        .eq(Blog::getId, blogId)
                        .setSql("thumbCount = thumbCount - 1")
                        .update();

                // 更新成功后才执行
                boolean success = update && this.removeById(thumbId);

                // 更新成功后，新增缓存
                if (success) {
                    String hashKey = RedisKeyUtil.getUserThumbKey(loginUser.getId());
                    String fieldKey = blogId.toString();
                    // 删除redis缓存
                    redisTemplate.opsForHash().delete(hashKey, fieldKey);
                    // 存入本地缓存
                    cacheManager.putIfPresent(hashKey, fieldKey, ThumbConstant.UN_THUMB_CONSTANT);
                }
                return success;
            });
        }
    }

    @Override
    public Boolean hasThumb(Long blogId, Long userId) {
       Object thumbIdObj = cacheManager.get(RedisKeyUtil.getUserThumbKey(userId), blogId.toString());

       if (thumbIdObj == null) {
           return false;
       }

       Long thumbId = Long.valueOf(thumbIdObj.toString());
       return !thumbId.equals(ThumbConstant.UN_THUMB_CONSTANT);
    }
}




