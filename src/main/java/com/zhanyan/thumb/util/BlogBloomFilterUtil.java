package com.zhanyan.thumb.util;

import cn.hutool.bloomfilter.BitMapBloomFilter;
import cn.hutool.bloomfilter.BloomFilterUtil;
import com.zhanyan.thumb.mapper.BlogMapper;
import com.zhanyan.thumb.model.entity.Blog;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BlogBloomFilterUtil {

    private static BitMapBloomFilter blogBloomFilter;

    @Resource
    private BlogMapper blogMapper;
    
    @PostConstruct
    public void init() {
        // 初始化布隆过滤器，预期元素数量10000，误判率0.01
        blogBloomFilter = BloomFilterUtil.createBitMap(1000);
        // 从数据库加载所有博客ID到布隆过滤器
        List<Blog> blogs = blogMapper.selectList(null);
        for (Blog blog : blogs) {
            blogBloomFilter.add(blog.getId().toString());
        }
    }
    
    public static boolean contains(Long blogId) {
        return blogBloomFilter.contains(blogId.toString());
    }
}
