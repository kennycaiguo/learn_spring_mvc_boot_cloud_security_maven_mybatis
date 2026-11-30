package org.kenny.mall.test;

import org.junit.jupiter.api.Test;
import org.kenny.proxy.common.ProxyUtil;
import org.kenny.proxy.common.TimerInvocationHandler;
import org.kenny.proxy.service.OrderService;
import org.kenny.proxy.service.ProductService;
import org.kenny.proxy.service.impl.OrderServiceImpl;
import org.kenny.proxy.service.impl.ProductServiceImpl;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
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
    @Test
    public void testDynamicProxy2() {
         //创建目标对象
         ProductService target = new ProductServiceImpl();
         //创建代理对象，并且实例化他的对象Proxy.newProxyInstance(类加载器，代理接口，调用处理器)
         ProductService proxy = (ProductService) Proxy.newProxyInstance(
                target.getClass().getClassLoader(),
                target.getClass().getInterfaces(),
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                        long start = System.currentTimeMillis();
                        Object result = method.invoke(target, args);
                        long end = System.currentTimeMillis();
                        System.out.println("执行"+target.getClass()+"类的"+method.getName()+"方法耗时"+(end-start)+"毫秒");
                        return result;
                    }
                }
        );
         //调用代理对象的代理方法来调用目标对象的方法
        System.out.println(proxy.getProductName());
        proxy.deleteById(3);
    }
    @Test
    public void testDynamicProxy3_lambda() {
         //创建目标对象
         ProductService target = new ProductServiceImpl();
         //创建代理对象，并且实例化他的对象Proxy.newProxyInstance(类加载器，代理接口，调用处理器)
         ProductService proxy = (ProductService) Proxy.newProxyInstance(
                target.getClass().getClassLoader(),
                target.getClass().getInterfaces(),
                (p,method,args)->{
                    long start = System.currentTimeMillis();
                    Object result = method.invoke(target, args);
                    long end = System.currentTimeMillis();
                    System.out.println("执行"+target.getClass()+"类的"+method.getName()+"方法耗时"+(end-start)+"毫秒");
                    return result;
                 }
        );
         //调用代理对象的代理方法来调用目标对象的方法
        System.out.println(proxy.getProductName());
        proxy.deleteById(3);
    }

    @Test
    public void testProxyUtil() {
        //ProductService target = new ProductServiceImpl();
        OrderService target1 = new OrderServiceImpl();
        //需要强制转换
//        ProductService proxy = (ProductService)ProxyUtil.getProxy(target);
//        System.out.println(proxy.getProductName());
//        proxy.deleteById(3);
         OrderService proxy = (OrderService) ProxyUtil.getProxy(target1);
         proxy.generate();
         proxy.detail();
         proxy.modify();


    }
    @Test
    public void testProxyUtilTransaction() {
        ProductService proxy = (ProductService)ProxyUtil.getProxyForTransaction(new ProductServiceImpl());
        System.out.println(proxy.getProductName());
        proxy.deleteById(3);
        System.out.println("===========================");
        OrderService proxy2 = (OrderService)ProxyUtil.getProxyForTransaction(new OrderServiceImpl());
        proxy2.generate();
        proxy2.detail();
        proxy2.modify();
    }
}
