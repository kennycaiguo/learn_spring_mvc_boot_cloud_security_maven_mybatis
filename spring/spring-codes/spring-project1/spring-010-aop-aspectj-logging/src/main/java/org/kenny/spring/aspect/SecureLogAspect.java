package org.kenny.spring.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component //切片类也是bean
@Aspect
public class SecureLogAspect {
    @Pointcut("execution(* org.kenny.spring.service.*.save*(..) )")
    public void save() {}

    @Pointcut("execution(* org.kenny.spring.service.*.delete*(..) )")
    public void delete() {}

    @Pointcut("execution(* org.kenny.spring.service.*.modify*(..) )")
    public void modify() {}

    //因为这里的需求是当用人调用了增删改方法才触发通知，不要一上来就触发通知，我们不要使用环绕通知，我们可以使用前置通知或者后置通知，
    //这里使用后置通知
    @After("save()||delete()||modify()")
    public void afterAdvice(JoinPoint joinPoint) {
        //获取当前系统时间
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String time = now.format(dtf);
        //可以通过jointPoint对象获取到类的信息以及方法信息，下获取方法签名对象
        Signature signature = joinPoint.getSignature();
        //signature.getDeclaringTypeName()可以获取方法签名所在的类
        //signature.getName()可以获取方法签名对于的方法名称
        System.out.println("操作员：Jack在"+time+"执行了"+signature.getDeclaringTypeName()+"类的"+signature.getName()+"方法");
    }
}
