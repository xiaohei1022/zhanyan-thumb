package com.zhanyan.thumb.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhanyan.thumb.constant.ThumbConstant;
import com.zhanyan.thumb.model.entity.Blog;
import com.zhanyan.thumb.model.entity.Thumb;
import com.zhanyan.thumb.model.entity.User;
import com.zhanyan.thumb.model.vo.BlogVO;
import com.zhanyan.thumb.service.BlogService;
import com.zhanyan.thumb.mapper.BlogMapper;
import com.zhanyan.thumb.service.ThumbService;
import com.zhanyan.thumb.service.UserService;
import com.zhanyan.thumb.util.RedisKeyUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
* @author xiaoh
* @description 针对表【blog】的数据库操作Service实现
* @createDate 2025-12-08 14:50:31
*/
@Service
public class BlogServiceImpl extends ServiceImpl<BlogMapper, Blog>
    implements BlogService{

    @Resource
    private UserService userService;

    @Resource
    @Lazy
    private ThumbService thumbService;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public BlogVO getBlogVOById(long blogId, HttpServletRequest request) {
        // 获取点赞信息
        Blog blog = this.getById(blogId);
        // 获取用户登录信息
        User loginUser = userService.getLoginUser(request);
        return this.getBlogVO(blog, loginUser);
    }

    @Override
    public List<BlogVO> getBlogVOList(List<Blog> blogList, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        Map<Long, Boolean> blogIdHasThumbMap = new HashMap<>();
        if (ObjUtil.isNotEmpty(loginUser)) {
            List<Object> blogIds = blogList.stream().map(blog -> blog.getId().toString()).collect(Collectors.toList());
            // 获取用户点赞集合（缓存）
            List<Object> thumbList = redisTemplate.opsForHash().multiGet(RedisKeyUtil.getUserThumbKey(loginUser.getId()), blogIds);
            for (int i = 0; i < thumbList.size(); i++) {
                Object blogThumb = thumbList.get(i);
                if (blogThumb == null) {
                    continue;
                }
                blogIdHasThumbMap.put(Long.valueOf(blogIds.get(i).toString()), true);
            }
        }

        return blogList.stream()
                .map(blog -> {
                    BlogVO blogVO = BeanUtil.copyProperties(blog, BlogVO.class);
                    blogVO.setHasThumb(blogIdHasThumbMap.get(blog.getId()));
                    return blogVO;
                })
                .toList();
    }

    private BlogVO getBlogVO(Blog blog, User loginUser) {
        BlogVO blogVO = new BlogVO();
        BeanUtil.copyProperties(blog, blogVO);

        if (loginUser == null) {
            return blogVO;
        }

        // 获取当前登录用户点赞博客
        Boolean exist = thumbService.hasThumb(blog.getId(), loginUser.getId());
        blogVO.setHasThumb(exist);
        return blogVO;
    }
}




