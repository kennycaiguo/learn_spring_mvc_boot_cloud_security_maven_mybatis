package org.kenny.spring.service;


import org.springframework.stereotype.Service;

import java.util.Random;

// 目标类
@Service("orderService")
public class OrderService {
    // 目标方法
    public void generate(){
        System.out.println("订单已生成！");
    }

    public Integer genNumber(){
        System.out.println("返回一个随机数：");
        //认为制造一个异常
//        System.out.println(10/0);
        Random random = new Random();
        return random.nextInt(100);
    }
}
