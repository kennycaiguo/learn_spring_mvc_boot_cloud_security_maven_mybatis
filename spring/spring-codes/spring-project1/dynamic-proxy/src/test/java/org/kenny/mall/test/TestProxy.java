package org.kenny.mall.test;

import org.junit.jupiter.api.Test;
import org.kenny.mall.service.OrderService;
import org.kenny.mall.service.impl.OrderServiceImpl;

import java.lang.reflect.Proxy;

public class TestProxy {
    @Test
    public void test(){
         //创建目标对象
         OrderService target = new OrderServiceImpl();
         //创建代理对象，并且实例化他的对象Proxy.newProxyInstance(类加载器，代理接口，调用处理器)
         OrderService proxy = (OrderService) Proxy.newProxyInstance(
                 OrderService.class.getClassLoader(),
                 new Class<?>[]{OrderService.class},
                 (p,method,arg)->{
                     System.out.println("前置增强: " + method.getName());
                     Object result = method.invoke(target, arg);
                     System.out.println("后置增强: " + method.getName());
                     return result;
                 }
         );
         //调用代理对象的代理方法来调用目标对象的方法
         proxy.generate();
         proxy.detail();
         proxy.modify();
    }
}
