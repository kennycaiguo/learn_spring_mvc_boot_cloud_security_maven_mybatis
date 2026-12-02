package org.kenny.bank.mapper;


import org.kenny.bank.entity.Account;

public interface AccountMapper {
    /**
     * 根据账户号码查询账户信息
     * @param actNo 账户号码
     * @return 账户对象
     */
    Account selectByActNo(String actNo);

    /**
     * 根据账户号码更新账户信息
     * @param account 账户对象，可以获取账户号码
     * @return 更新的记录条数，1表示更新成功，其它值表示更新失败
     */
    int updateBalanceByActNo(Account account);

    /**
     * 保存账户信息
     * @param account
     */
    void insert(Account account);
}
