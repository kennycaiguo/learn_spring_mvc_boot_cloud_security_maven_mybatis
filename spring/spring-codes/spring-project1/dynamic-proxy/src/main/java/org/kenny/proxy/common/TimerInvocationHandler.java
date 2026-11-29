package org.kenny.proxy.common;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;

public class TimerInvocationHandler implements InvocationHandler {
     private Object target; //目标对象
     //这里只能够通过构造函数给目标对象赋值
     public TimerInvocationHandler(Object target) {
        this.target = target;
     }
    /***
     * 这个方法在代理对象执行代理方法的时候会自动调用
     * @param proxy 调用次回调函数的代理对象
     * @param method 代理方法，也就是目标对象的方法
     * @param args  调用method方法需要的参数
     * @return 必须把目标对象的目标方法的返回值返回
     */
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        //前增强
        long start = System.currentTimeMillis();
        //调用目标方法
        Object retVal = method.invoke(target, args);
        //后增强
        long end = System.currentTimeMillis();
        System.out.println("执行"+target.getClass()+"类的"+method.getName()+"方法耗时"+(end-start)+"毫秒");
        //返回值必须是目标对象的目标方法的返回值
        return retVal;
    }
}
