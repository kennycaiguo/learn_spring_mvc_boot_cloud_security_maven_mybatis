package org.kenny.bank.service;

import org.kenny.bank.entity.Account;
import org.kenny.bank.mapper.AccountMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

@Service("i2")
public class IsolationService2 {
    @Autowired
    private AccountMapper accountMapper;
    @Transactional(timeout = 10) //注解的默认事务隔离级别是 Isolation.DEFAULT（即使用底层数据库的默认隔离级别）
    public void save(Account account){
        accountMapper.insert(account);
        //模拟网络延迟
        try {
            TimeUnit.SECONDS.sleep(20);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
         //纯java代码引发的延迟不会触发timeout参数的检查
         //触发超时检查需要执行一个SQL语句
         accountMapper.selectByActNo("act-001"); //注解里面的timeout只是对应sql语句才有用。
    }
}
