package com.zhanyan.thumb.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhanyan.thumb.constant.UserConstant;
import com.zhanyan.thumb.model.entity.User;
import com.zhanyan.thumb.service.UserService;
import com.zhanyan.thumb.mapper.UserMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;

/**
* @author xiaoh
* @description 针对表【user】的数据库操作Service实现
* @createDate 2025-12-08 14:47:08
*/
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User>
    implements UserService{

    @Override
    public User getLoginUser(HttpServletRequest request) {
        return (User) request.getSession().getAttribute(UserConstant.LOGIN_USER);
    }
}




