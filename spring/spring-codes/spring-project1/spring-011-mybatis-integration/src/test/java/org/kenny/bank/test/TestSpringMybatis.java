package org.kenny.bank.test;

import org.junit.jupiter.api.Test;
import org.kenny.bank.config.SpringConfig;
import org.kenny.bank.service.AccountService;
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
}
