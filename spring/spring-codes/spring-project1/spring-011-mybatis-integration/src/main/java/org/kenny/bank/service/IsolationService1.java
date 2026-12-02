package org.kenny.bank.service;

import org.kenny.bank.entity.Account;
import org.kenny.bank.mapper.AccountMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service("i1")
public class IsolationService1 {
    @Autowired
    private AccountMapper accountMapper;
//    @Transactional(isolation = Isolation.READ_UNCOMMITTED) //事务隔离级别是，读取未提交，可以读取别的事务未提交的数据
    @Transactional(isolation = Isolation.READ_COMMITTED) //事务隔离级别是，读取已提交，只能读取别的事务提交了的数据，读不到未提交的
    public Account getAccount(String actNo){
        return accountMapper.selectByActNo(actNo);
    }
}
