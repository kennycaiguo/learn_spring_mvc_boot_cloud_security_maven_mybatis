package org.kenny.bank.service;

import org.kenny.bank.entity.Account;

import java.math.BigDecimal;

public interface AccountService {
    /**
     * 转账方法
     * @param fromAct 转出账号
     * @param toAct   转入账号
     * @param amount  转账数额
     */
    void transfer(String fromAct, String toAct, BigDecimal amount);
}
