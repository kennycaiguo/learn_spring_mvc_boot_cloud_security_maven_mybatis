package org.kenny.spring.aop.service.impl;

import org.kenny.spring.aop.service.UserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {
    //需要使用aop添加事务
    @Override
    public void saveUser() {
        System.out.println("正在保存用户信息。。。");
    }
}
