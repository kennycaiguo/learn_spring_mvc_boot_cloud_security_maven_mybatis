package org.kenny.bank.service.impl;

import org.kenny.bank.entity.Account;
import org.kenny.bank.mapper.AccountMapper;
import org.kenny.bank.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service   //标注这个类是bean，会纳入IoC容器的管理
//@Transactional //开启事务功能的注解，现在类上面使得这个类的所有方法都支持事务
public class AccountServiceImpl implements AccountService {
    @Autowired
    private AccountMapper accountMapper;
    @Override
    @Transactional //写在一个方法上，就只有这个方法支持事务
    public void transfer(String fromActNo, String toActNo, BigDecimal amount) {
         //查询转出账户信息
        Account fromAct = accountMapper.selectByActNo(fromActNo);
        //判断余额是否充足
        if (fromAct.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("余额不足");
        }
        //这里是余额足够的情况
        Account toAct = accountMapper.selectByActNo(toActNo);
        //转账
        fromAct.setBalance(fromAct.getBalance().subtract(amount)); //转出账户
        toAct.setBalance(toAct.getBalance().add(amount)); //转入账户
        //更新数据库
        int count = accountMapper.updateBalanceByActNo(fromAct);
        count += accountMapper.updateBalanceByActNo(toAct);
        if (count !=2) { //转账失败
            throw new RuntimeException("转账失败");
        }
    }
}
