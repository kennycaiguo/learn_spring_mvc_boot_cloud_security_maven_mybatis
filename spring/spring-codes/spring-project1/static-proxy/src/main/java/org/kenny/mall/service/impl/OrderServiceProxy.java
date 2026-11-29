package org.kenny.mall.service.impl;

import org.kenny.mall.service.OrderService;

public class OrderServiceProxy implements OrderService {

    //定义一个目标接口的属性,这里不用使用实现类，目的就是使得我们的代理类可以代理所有实现这个接口的类
    private OrderService target;

    //通过构造函数赋值
    public OrderServiceProxy(OrderService target) {
        this.target = target;
    }


    @Override
    public void generate() {
        long start = System.currentTimeMillis();
        target.generate();
        long end = System.currentTimeMillis();
        System.out.println("generate()耗时"+(end-start)+"毫秒");
    }

    @Override
    public void detail() {
        long start = System.currentTimeMillis();
        target.detail();
        long end = System.currentTimeMillis();
        System.out.println("detail()耗时"+(end-start)+"毫秒");

    }

    @Override
    public void modify() {
        long start = System.currentTimeMillis();
        target.modify();
        long end = System.currentTimeMillis();
        System.out.println("modify()耗时"+(end-start)+"毫秒");

    }
}
