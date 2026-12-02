package org.kenny.spring.aop.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

@Component //切片类也是bean，需要放入IoC容器
@Aspect
public class TransactionAspect {

    @Pointcut("execution(* org.kenny.spring.aop.service.*.save*(..))")
    public void savePointCut() {}

    @Pointcut("execution(* org.kenny.spring.aop.service.*.delete*(..))")
    public void deletePointCut() {}

    @Pointcut("execution(* org.kenny.spring.aop.service.*.update*(..))")
    public void updatePointCut() {}

    //可以在一个注解里面使用多个切点表达式，他们之间用||隔开
    @Around("savePointCut()||deletePointCut()||updatePointCut()") //查询方法不使用事务，增删改都需要使用事务
    public Object around(ProceedingJoinPoint pJoinPoint) throws Throwable {
        Object result = null;
        try {
             System.out.println("开启事务");
             result = pJoinPoint.proceed();
             System.out.println("提交事务");
        } catch (Throwable e) {
            System.out.println("回滚事务");
            throw new RuntimeException(e);
        }
        return result;
    }
}
