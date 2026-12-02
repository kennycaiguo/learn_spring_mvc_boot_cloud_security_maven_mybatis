package org.kenny.spring.test;

import org.junit.jupiter.api.Test;
import org.kenny.spring.config.SpringConfig;
import org.kenny.spring.service.ProductService;
import org.kenny.spring.service.UserService;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class TestSpringAopLog {
    @Test
    public void test01() {
        ApplicationContext context = new AnnotationConfigApplicationContext(SpringConfig.class);
        UserService userService = context.getBean(UserService.class);
        userService.getUser(); //没有触发代理方法
        userService.saveUser();//触发代理方法
        userService.deleteUser();//触发代理方法
        userService.modifyUser();//触发代理方法
        System.out.println("=========================================================");
        ProductService productService = context.getBean(ProductService.class);
        productService.getProduct();
        productService.deleteProduct();
        productService.saveProduct();
        productService.modifyProduct();
    }
}
