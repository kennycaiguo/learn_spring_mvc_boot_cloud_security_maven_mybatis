package org.kenny.proxy.common;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;

public class ProxyUtil {
    public static Object getProxy(Object target){
        return  Proxy.newProxyInstance(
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
    }
    //处理事务代理方法
    public static Object getProxyForTransaction(Object target){
        return  Proxy.newProxyInstance(
                target.getClass().getClassLoader(),
                target.getClass().getInterfaces(),
                (p,method,args)->{
                    Object result = null;
                    try {
                        //开启事务，这里用输出语句来模拟
                        System.out.println("开启事务");
                        result = method.invoke(target, args);
                        //提交事务
                        System.out.println("提交事务");

                    } catch (Exception e) {
                        //遇到异常回滚事务
                        System.out.println("回滚事务");
                    }
                    return result;
                }
        );
    }
}
