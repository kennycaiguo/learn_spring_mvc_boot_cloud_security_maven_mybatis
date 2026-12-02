package org.kenny.spring.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

import java.util.Random;

@Aspect    //把一个类声明为切面类
@Component //纳入IoC容器的管理
public class MyAspect {

    //可复用的切点表达式函数
    @Pointcut("execution(* org.kenny.spring..*(..))")
    public void pointCut() {}

    // 前置通知
    @Before("pointCut()")
//    @Before("execution(* org.kenny.spring.service.OrderService.*(..))") //ok
    public void beforeAdvice(JoinPoint joinPoint) {
        System.out.println("前置通知");
    }
    //后置通知
    @After("pointCut()")
    public void afterAdvice(JoinPoint joinPoint) {
        System.out.println("后置通知");
    }
    //环绕通知，重要方法！！！
    /***
     * 环绕通知比较特别，参数有要求：
     * 参数不能写JoinPoint
     * 需要写ProceedingJoinPoint
     * 最佳实践是：需要给中国通知方法设置一个返回值，不管目标对象的目标方法有没有返回值
     * 因为如果目标方法有返回值，这个通知方法没有返回值的话，是无法拿到执行目标方法的返回值的。
     */
    @Around("pointCut()")
    public Object aroundAdvice(ProceedingJoinPoint pJoinPoint) throws Throwable {
        System.out.println("环绕通知开始");
        //这里可以调用目标,或者根据条件来决定是否做某些操作
        //调用目标方法，将返回值返回，需要使用ProceedingJoinPoint类型的参数了
//        Object retVal = null;
//        try {
//            retVal = pJoinPoint.proceed();
//        } catch (Throwable e) {
//            e.printStackTrace();
//            //回滚事务代码。。。
//            throw new RuntimeException(e); //处理了异常仍然需要把它往上抛
//        }
        //用随机数方式来决定是否调用目标方法
//        Object retVal= null;
//        Random random = new Random();
//        int count = random.nextInt(11);
//        System.out.println("count："+count);
//        if (count > 5) {
//            retVal = pJoinPoint.proceed();
//        }
        Object retVal= null;
        retVal = pJoinPoint.proceed();
        System.out.println("环绕通知结束");
        //必须把获取到的返回值再次返回，否则外面拿不到结果或者是null
        return retVal;

    }
    //返回后通知
    @AfterReturning("pointCut()")
    public void afterReturn(JoinPoint joinPoint) {
        System.out.println("返回后通知");
    }
    //异常后通知
    @AfterThrowing("pointCut()")
    public void afterThrowing(JoinPoint joinPoint) {
        System.out.println("异常后通知");
    }


}
