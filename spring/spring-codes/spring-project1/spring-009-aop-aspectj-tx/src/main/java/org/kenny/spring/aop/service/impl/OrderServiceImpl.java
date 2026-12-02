package org.kenny.spring.aop.service.impl;

import org.kenny.spring.aop.service.OrderService;
import org.springframework.stereotype.Service;

@Service
public class OrderServiceImpl implements OrderService {

    //需要使用aop添加事务
    @Override
    public void saveOrder() {
        System.out.println("正在生成订单。。。");
    }

    @Override
    public void test() {
        System.out.println("OrderService里面的测试方法");
    }
}
