package org.kenny.bank.service;

import org.kenny.bank.entity.Account;
import org.kenny.bank.mapper.AccountMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class MyService1 {
    @Autowired
    private AccountMapper accountMapper;

    @Autowired
    private MyService2 myService2;

    @Transactional(propagation = Propagation.REQUIRED)
    public void save(Account account) {
        accountMapper.insert(account);

        try {
            Account act = new Account();
            act.setActNo("act-004");
            act.setBalance(new BigDecimal(100));
            myService2.save(act);
        } catch (Exception e) {

        }
    }
}
