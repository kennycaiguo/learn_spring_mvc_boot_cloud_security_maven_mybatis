package org.kenny.spring.test;

import org.junit.jupiter.api.Test;
import org.kenny.spring.config.SpringConfig;
import org.kenny.spring.service.OrderService;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import java.io.ObjectInputFilter;

public class TestSpringAop {
    @Test
    public void test01() {
       //实例化spring容器的上下文对象,通过加载类路径下面的beans.xml配置文件来实现
       ApplicationContext context=new ClassPathXmlApplicationContext("spring-aop-aspectj.xml");
       OrderService service = context.getBean("orderService", OrderService.class);
       service.generate();
    }

    //测试全注解开发的测试方法
    @Test
    public void test02() {
        //实例化spring容器的上下文对象,通过注解应用程序上下文类来实例化
        ApplicationContext context=new AnnotationConfigApplicationContext(SpringConfig.class);
//        OrderService service = context.getBean("orderService", OrderService.class);
        OrderService service = context.getBean(OrderService.class);
//        service.generate();
        System.out.println(service.genNumber());
    }
}
