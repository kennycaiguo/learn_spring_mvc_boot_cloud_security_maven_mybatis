package org.kenny.spring.aop.test;

import org.junit.jupiter.api.Test;
import org.kenny.spring.aop.config.SpringConfig;
import org.kenny.spring.aop.service.OrderService;
import org.kenny.spring.aop.service.UserService;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class TestAopTx {
    @Test
    public void test01() {
        ApplicationContext context = new AnnotationConfigApplicationContext(SpringConfig.class);
        UserService userService = context.getBean(UserService.class);
        userService.saveUser();
        OrderService orderService = context.getBean(OrderService.class);
        orderService.saveOrder();
        orderService.test();
    }
}
