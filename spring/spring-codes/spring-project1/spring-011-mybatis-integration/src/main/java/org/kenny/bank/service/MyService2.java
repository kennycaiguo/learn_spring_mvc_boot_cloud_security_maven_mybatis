package org.kenny.bank.service;

import org.kenny.bank.entity.Account;
import org.kenny.bank.mapper.AccountMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MyService2 {
    @Autowired
    private AccountMapper accountMapper;

//    @Transactional(propagation = Propagation.REQUIRED)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void save(Account account) {
        accountMapper.insert(account);
        //故意制造一个异常
        System.out.println(10/0);
    }
}
