package org.kenny.mall.test;

import net.sf.cglib.proxy.Enhancer;
import net.sf.cglib.proxy.MethodInterceptor;
import net.sf.cglib.proxy.MethodProxy;
import org.junit.jupiter.api.Test;
import org.kenny.mall.service.UserService;

import java.lang.reflect.Method;

public class TestCGLIBProxy {
    @Test
    public void testCGLIBProxy1(){
        UserService target = new UserService();
        //1.创建一个Enhancer
        Enhancer enhancer = new Enhancer();
        //2.指定要代理的类
        enhancer.setSuperclass(UserService.class);
        //3.指定回调方法,需要一个MethodInterceptor
        enhancer.setCallback(new MethodInterceptor() {
            //Object o是代理对象，Method method是目标方法，Object[] objects发目标方法的参数
            //MethodProxy methodProxy是cglib对目标方法进行增强的一个对象，用它来调用目标方法效率高
            @Override
            public Object intercept(Object o, Method method, Object[] objects, MethodProxy methodProxy) throws Throwable {
                //前增强
                System.out.println(target.getClass().getName()+"."+method.getName()+"()开始调用...");
                //这里有2种写法，
                // 写法1.使用原始的反射机制调用
                Object valObj = method.invoke(target,objects);
                //后增强
                System.out.println(target.getClass().getName()+"."+method.getName()+"()调用完成...");
                return valObj;
            }
        });
        //4.创建代理对象
        UserService proxy = (UserService) enhancer.create();
        proxy.login();
        proxy.logout();
    }
    @Test
    public void testCGLIBProxy2(){
        UserService target = new UserService();
        //1.创建一个Enhancer
        Enhancer enhancer = new Enhancer();
        //2.指定要代理的类
        enhancer.setSuperclass(UserService.class);
        //3.指定回调方法,需要一个MethodInterceptor
        enhancer.setCallback(new MethodInterceptor() {
            //Object o是代理对象，Method method是目标方法，Object[] objects发目标方法的参数
            //MethodProxy methodProxy是cglib对目标方法进行增强的一个对象，用它来调用目标方法效率高
            @Override
            public Object intercept(Object o, Method method, Object[] objects, MethodProxy methodProxy) throws Throwable {
                //前增强
                System.out.println(target.getClass().getName()+"."+method.getName()+"()开始调用...");
                //这里有2种写法，
                // 写法1.使用原始的反射机制调用
//                Object valObj = method.invoke(target,objects); //第一个参数是目标对象
                //写法2.使用methodProxy对象
                Object valObj =methodProxy.invokeSuper(o,objects); //第一个参数是代理对象
                //后增强
                System.out.println(target.getClass().getName()+"."+method.getName()+"()调用完成...");
                return valObj;
            }
        });
        //4.创建代理对象
        UserService proxy = (UserService) enhancer.create();
        proxy.login();
        proxy.logout();
    }
}
