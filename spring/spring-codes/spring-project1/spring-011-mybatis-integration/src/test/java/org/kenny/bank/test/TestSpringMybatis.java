package org.kenny.bank.test;

import org.junit.jupiter.api.Test;
import org.kenny.bank.config.SpringConfig;
import org.kenny.bank.entity.Account;
import org.kenny.bank.service.AccountService;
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
}
