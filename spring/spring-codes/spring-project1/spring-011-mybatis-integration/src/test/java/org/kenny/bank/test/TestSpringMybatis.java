package org.kenny.bank.test;

import org.junit.jupiter.api.Test;
import org.kenny.bank.config.SpringConfig;
import org.kenny.bank.entity.Account;
import org.kenny.bank.service.AccountService;
import org.kenny.bank.service.IsolationService1;
import org.kenny.bank.service.IsolationService2;
import org.kenny.bank.service.MyService1;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import java.math.BigDecimal;

public class TestSpringMybatis {
    @Test
    public void test01() {
        ApplicationContext context = new AnnotationConfigApplicationContext(SpringConfig.class);
        AccountService accountService = context.getBean(AccountService.class);
        accountService.transfer("act-001","act-002",new BigDecimal("10000.0"));
    }
    @Test
    public void test02() {
        ApplicationContext context = new AnnotationConfigApplicationContext(SpringConfig.class);
        MyService1 myService1 = context.getBean(MyService1.class);
        Account account = new Account();
        account.setActNo("act-003");
        account.setBalance(new BigDecimal("200.0"));
        myService1.save(account);

    }
    @Test
    public void test03() {
        ApplicationContext context = new AnnotationConfigApplicationContext(SpringConfig.class);
        IsolationService1 isolationService1 = context.getBean(IsolationService1.class);
        System.out.println(isolationService1.getAccount("act-004"));
    }
    @Test
    public void test04() {
        ApplicationContext context = new AnnotationConfigApplicationContext(SpringConfig.class);
        IsolationService2 isolationService2 = context.getBean(IsolationService2.class);
        Account account = new Account();
        account.setActNo("act-004");
        account.setBalance(new BigDecimal("100000"));
        isolationService2.save(account);
    }
}
