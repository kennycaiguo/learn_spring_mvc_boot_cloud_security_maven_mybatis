package org.kenny.mall.test;

import org.junit.jupiter.api.Test;
import org.kenny.proxy.common.TimerInvocationHandler;
import org.kenny.proxy.service.OrderService;
import org.kenny.proxy.service.impl.OrderServiceImpl;

import java.lang.reflect.Proxy;

public class TestProxy {
    @Test
    public void testDynamicProxy() {
         //创建目标对象
         OrderService target = new OrderServiceImpl();
         //创建代理对象，并且实例化他的对象Proxy.newProxyInstance(类加载器，代理接口，调用处理器)
         OrderService proxy = (OrderService) Proxy.newProxyInstance(
                 target.getClass().getClassLoader(),
                 target.getClass().getInterfaces(),
                 new TimerInvocationHandler(target)
         );
         //调用代理对象的代理方法来调用目标对象的方法
         proxy.generate();
         proxy.detail();
         proxy.modify();
    }
}
