# Spring对事务的支持

## 事务概述

* 什么是事务
  * 在一个业务流程当中，通常需要多条DML（insert delete update）语句共同联合才能完成，这多条DML语句必须同时成功，或者同时失败，这样才能保证数据的安全。
  * 多条DML要么同时成功，要么同时失败，这叫做事务。
  * 事务：Transaction（tx）
* 事务的四个处理过程：
  * 第一步：开启事务 (start transaction)
  * 第二步：执行核心业务代码
  * 第三步：提交事务（如果核心业务处理过程中没有出现异常）(commit transaction)
  * 第四步：回滚事务（如果核心业务处理过程中出现异常）(rollback transaction)
* 事务的四个特性：
  * A 原子性：事务是最小的工作单元，不可再分。
  * C 一致性：事务要求要么同时成功，要么同时失败。事务前和事务后的总量不变。
  * I 隔离性：事务和事务之间因为有隔离性，才可以保证互不干扰。
  * D 持久性：持久性是事务结束的标志。

## 引入事务场景

以银行账户转账为例学习事务。两个账户act-001和act-002。act-001账户向act-002账户转账10000，必须同时成功，或者同时失败。（一个减成功，一个加成功， 这两条update语句必须同时成功，或同时失败。）

采用三层架构搭建：

![1749727730298-3fbf26a7-40a4-4ee2-bd8b-6ed01adec552.png](./note14-Spring对事务的支持.assets/1749727730298-3fbf26a7-40a4-4ee2-bd8b-6ed01adec552-552361.png)

### 没有异常时

模块名：spring-013-tx-bank（将之前spring和mybatis集成的代码完全拷贝到当前模块中。）

执行结果：

![1763901498342-1c544b5d-7f7c-4d3e-8b80-3fab3d9d7824.png](./note14-Spring对事务的支持.assets/1763901498342-1c544b5d-7f7c-4d3e-8b80-3fab3d9d7824-324954.png)

数据变化：

![1666497727323-b2ca34c9-99c6-4b23-8d3b-8dbe3009d3e9.png](./note14-Spring对事务的支持.assets/1666497727323-b2ca34c9-99c6-4b23-8d3b-8dbe3009d3e9-048123.png)

### 模拟异常后

执行结果：

![1763901514771-99a5964c-e344-4ed6-b879-649b329fffd4.png](./note14-Spring对事务的支持.assets/1763901514771-99a5964c-e344-4ed6-b879-649b329fffd4-398338.png)

数据库表中数据：

![1666497824308-bdd8f11f-8f99-4195-81c4-c37721627f4c.png](./note14-Spring对事务的支持.assets/1666497824308-bdd8f11f-8f99-4195-81c4-c37721627f4c-777489.png)

**<font style="color:#E8323C;">丢了1万。</font>**

**<font style="color:#E8323C;"></font>**

## Spring对事务的支持

### Spring实现事务的两种方式

* 编程式事务
  * 通过编写代码的方式来实现事务的管理。
* 声明式事务
  * **基于注解方式（****<font style="color:#DF2A3F;">掌握这种方式</font>****）**
  * 基于XML配置方式

### Spring事务管理API

Spring对事务的管理底层实现方式是基于AOP实现的。采用AOP的方式进行了封装。所以Spring专门针对事务开发了一套API，API的核心接口如下：

![1666504216275-1b6a9ac4-6958-4cdf-9323-7a79a08d059d.png](./note14-Spring对事务的支持.assets/1666504216275-1b6a9ac4-6958-4cdf-9323-7a79a08d059d-665776.png)

PlatformTransactionManager接口：spring事务管理器的核心接口。在\*\*<font style="color:#E8323C;">Spring</font>\*\*中它有两个实现：

* DataSourceTransactionManager：支持JdbcTemplate、MyBatis、Hibernate等事务管理。
* JtaTransactionManager：支持分布式事务管理。

如果要在Spring中使用JdbcTemplate、MyBatis、Hibernate，就要使用DataSourceTransactionManager来管理事务。（Spring内置写好了，可以直接用。）

### 声明式事务之注解实现方式

* 第一步：在spring配置文件中配置事务管理器。

```xml
<bean id="transactionManager" class="org.springframework.jdbc.datasource.DataSourceTransactionManager">
  <property name="dataSource" ref="dataSource"/>
</bean>
```

* 第二步：在spring配置文件中引入tx命名空间。

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
       xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
       xmlns:context="http://www.springframework.org/schema/context"
       xmlns:tx="http://www.springframework.org/schema/tx"
       xsi:schemaLocation="http://www.springframework.org/schema/beans http://www.springframework.org/schema/beans/spring-beans.xsd
                           http://www.springframework.org/schema/context http://www.springframework.org/schema/context/spring-context.xsd
                           http://www.springframework.org/schema/tx http://www.springframework.org/schema/tx/spring-tx.xsd">
```

* 第三步：在spring配置文件中配置“事务注解驱动器”，开启注解的方式控制事务。

```xml
<tx:annotation-driven transaction-manager="transactionManager"/>
```

* 第四步：在service类上或方法上添加@Transactional注解

在类上添加该注解，该类中所有的方法都有事务。在某个方法上添加该注解，表示只有这个方法使用事务。

```java
package com.jkweilai.bank.service.impl;

import com.jkweilai.bank.mapper.AccountMapper;
import com.jkweilai.bank.entity.Account;
import com.jkweilai.bank.service.AccountService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("accountService")
@Transactional
public class AccountServiceImpl implements AccountService {

    @Autowired
    private AccountMapper accountMapper;

    @Override
    public void transfer(String fromActno, String toActno, double money) {
        // 查询账户余额是否充足
        Account fromAct = accountMapper.selectByActno(fromActno);
        if (fromAct.getBalance() < money) {
            throw new RuntimeException("账户余额不足");
        }
        // 余额充足，开始转账
        Account toAct = accountMapper.selectByActno(toActno);
        fromAct.setBalance(fromAct.getBalance() - money);
        toAct.setBalance(toAct.getBalance() + money);
        int count = accountMapper.update(fromAct);

        // 模拟异常
        String s = null;
        s.toString();

        count += accountMapper.update(toAct);
        if (count != 2) {
            throw new RuntimeException("转账失败，请联系银行");
        }
    }
}

```

当前数据库表中的数据：

![1666505321919-85dd9adb-bceb-49ef-826f-5a3ddf7699a0.png](./note14-Spring对事务的支持.assets/1666505321919-85dd9adb-bceb-49ef-826f-5a3ddf7699a0-249602.png)

执行测试程序：

![1763901573349-937ac896-28c4-41a6-b719-d2f1c0f6a8d9.png](./note14-Spring对事务的支持.assets/1763901573349-937ac896-28c4-41a6-b719-d2f1c0f6a8d9-801171.png)

虽然出现异常了，再次查看数据库表中数据：

![1666505321919-85dd9adb-bceb-49ef-826f-5a3ddf7699a0.png](./note14-Spring对事务的支持.assets/1666505321919-85dd9adb-bceb-49ef-826f-5a3ddf7699a0-249602.png)

通过测试，发现数据没有变化，事务起作用了。

### 事务属性

#### 事务属性包括哪些

![1666506552984-8a4f9d42-73ba-4ded-853d-564d27340db5.png](./note14-Spring对事务的支持.assets/1666506552984-8a4f9d42-73ba-4ded-853d-564d27340db5-766600.png)

事务中的重点属性：

* 事务传播行为  propagation

* 事务隔离级别  isolation

* 事务超时         timeout

* 只读事务         readonly

* 设置出现哪些异常回滚事务  rollBackFor

* 设置出现哪些异常不回滚事务 noRollBackFor

  

#### 事务传播行为

什么是事务的传播行为？

在 `service1` 类中有 `a()` 方法，在 `service2` 类中有 `b()` 方法，`a()` 方法上有事务，`b()` 方法上也有事务，当 `a()` 方法执行过程中调用了 `b()` 方法，事务是如何传递的？合并到一个事务里？还是开启一个新的事务？这就是事务传播行为。

![image-20261202112537326](./note14-Spring对事务的支持.assets/image-20261202112537326.png)

事务传播行为在spring框架中被定义为枚举类型：

![1666505960049-06173489-15fc-4d16-94f3-1a9025f85d8c.png](./note14-Spring对事务的支持.assets/1666505960049-06173489-15fc-4d16-94f3-1a9025f85d8c-103604.png)

一共有七种传播行为：

* REQUIRED：支持当前事务，如果不存在就新建一个(默认)**<font style="color:#E8323C;">【有就加入，没有就新建】</font>**
* SUPPORTS：支持当前事务，如果当前没有事务，就以非事务方式执行\*\*<font style="color:#E8323C;">【有就加入，没有就不管了】</font>\*\*
* MANDATORY：<font style="color:rgb(77, 77, 77);">必须运行在一个事务中，如果当前没有事务正在发生，将抛出一个异常</font>**<font style="color:#E8323C;">【有就加入，没有就抛异常】</font>**
* REQUIRES_NEW：**<font style="color:#E8323C;">【不管有没有，直接开启一个新事务，开启的新事务和之前的事务不存在嵌套关系，之前事务被挂起，</font>****<font style="color:rgb(15, 17, 21);">挂起就是把当前事务暂停，等新事务完成后，再恢复继续执行，两者是完全独立的（回滚互不影响）</font>****<font style="color:#E8323C;">】</font>**,两个事务是平行关系，一个事务回滚不会导致另外一个事务回滚
* NOT_SUPPORTED：<font style="color:rgb(77, 77, 77);">以非事务方式运行，如果有事务存在，挂起当前事务</font>**<font style="color:#E8323C;">【不支持事务，存在就挂起】</font>**
* NEVER：<font style="color:rgb(77, 77, 77);">以非事务方式运行，如果有事务存在，抛出异常</font>**<font style="color:#E8323C;">【不支持事务，存在就抛异常】</font>**
* NESTED：<font style="color:rgb(77, 77, 77);">如果当前正有一个事务在进行中，则该方法应当运行在一个嵌套式事务中。被嵌套的事务可以独立于外层事务进行提交或回滚。如果外层事务不存在，行为就像REQUIRED一样。</font>**<font style="color:#E8323C;">【当前有事务的话，就在这个事务里再嵌套一个基于保存点的依赖子事务，嵌套的事务可以独立的提交和回滚。当前没有事务就和REQUIRED一样。嵌套事务的特点是：外层回滚会导致内层回滚】</font>**

<font style="color:rgb(77, 77, 77);">在代码中设置事务的传播行为：</font>

```java
@Transactional(propagation = Propagation.REQUIRED)
```

可以编写程序测试一下传播行为：**<font style="color:#DF2A3F;">需要分成两个类来进行测试，在一个类中测不出来，主要原因是Spring的事务管理是基于AOP代理的，而在同一个类内部的方法调用不会经过事务拦截器（不会经过代理）。</font>****<font style="color:#117CEE;">本类中的 A 调用 B，一切以 A 的事务状态为准</font>****<font style="color:#DF2A3F;">（或者说：B 的事务注解在本类内部调用时完全失效）。可以在上面银行账户转账的 </font>**<code>**<font style="color:#DF2A3F;">AccountService</font>**</code>**<font style="color:#DF2A3F;">中添加一个方法 </font>**<code>**<font style="color:#DF2A3F;">transfer2()</font>**</code>**<font style="color:#DF2A3F;">，该方法上不添加 </font>**<code>**<font style="color:#DF2A3F;">@Transactional</font>**</code>**<font style="color:#DF2A3F;">注解，让它调用 </font>**<code>**<font style="color:#DF2A3F;">transfer()</font>**</code>**<font style="color:#DF2A3F;">方法，然后再测试类中调用 </font>**<code>**<font style="color:#DF2A3F;">transfer2()</font>**</code>**<font style="color:#DF2A3F;">方法，你会发现即使</font>**<code>**<font style="color:#DF2A3F;">transfer()</font>**</code>**<font style="color:#DF2A3F;">方法上有 </font>**<code>**<font style="color:#DF2A3F;">@Transactional</font>**</code>**<font style="color:#DF2A3F;">注解，事务也是无效的，因为 </font>**<code>**<font style="color:#DF2A3F;">transfer2()</font>**</code>**<font style="color:#DF2A3F;">上没有事务。</font>**

`@Transactional` 注解的默认传播行为是 **`REQUIRED`**（对应 `Propagation.REQUIRED`）

```java
@Transactional(propagation = Propagation.REQUIRED)
public void save(Account act) {

    // 这里调用dao的insert方法。
    accountDao.insert(act); // 保存act-003账户

    // 创建账户对象
    Account act2 = new Account("act-004", 1000.0);
    try {
        accountService.save(act2); // 保存act-004账户
    } catch (Exception e) {

    }
    // 继续往后进行我当前1号事务自己的事儿。
}
```

```java
@Override
//@Transactional(propagation = Propagation.REQUIRED)
@Transactional(propagation = Propagation.REQUIRES_NEW)
public void save(Account act) {
    accountDao.insert(act);
    // 模拟异常
    String s = null;
    s.toString();

    // 事儿没有处理完，这个大括号当中的后续也许还有其他的DML语句。
}
```

#### <font style="color:rgb(77, 77, 77);">事务隔离级别</font>

在Spring代码中如何设置隔离级别？

隔离级别在spring中以枚举类型存在：

![1666508609641-2c838566-7334-4cf1-b452-0fed9aaebf3d.png](./note14-Spring对事务的支持.assets/1666508609641-2c838566-7334-4cf1-b452-0fed9aaebf3d-926573.png)

```java
@Transactional(isolation = Isolation.READ_COMMITTED)
```

测试事务隔离级别：READ_UNCOMMITTED 和 READ_COMMITTED

怎么测试：一个service负责插入，一个service负责查询。负责插入的service要模拟延迟。

```java
package com.jkweilai.bank.service.impl;

import com.jkweilai.bank.mapper.AccountMapper;
import com.jkweilai.bank.entity.Account;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service("i1")
public class IsolationService1 {

    @Autowired
    private AccountMapper accountMapper;

    // 1号
    // 负责查询
    // 当前事务可以读取到别的事务没有提交的数据。
    //@Transactional(isolation = Isolation.READ_UNCOMMITTED)
    // 对方事务提交之后的数据我才能读取到。
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void getByActno(String actno) {
        Account account = accountMapper.selectByActno(actno);
        System.out.println("查询到的账户信息：" + account);
    }

}

```

```java
package com.jkweilai.bank.service.impl;

import com.jkweilai.bank.mapper.AccountMapper;
import com.jkweilai.bank.entity.Account;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("i2")
public class IsolationService2 {

    @Autowired
    private AccountMapper accountMapper;

    // 2号
    // 负责insert
    @Transactional
    public void save(Account act) {
        accountMapper.insert(act);
        // 睡眠一会
        try {
            Thread.sleep(1000 * 20);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

}

```

测试程序

```java
@Test
public void testIsolation1(){
    ApplicationContext applicationContext = new ClassPathXmlApplicationContext("spring.xml");
    IsolationService1 i1 = applicationContext.getBean("i1", IsolationService1.class);
    i1.getByActno("act-004");
}

@Test
public void testIsolation2(){
    ApplicationContext applicationContext = new ClassPathXmlApplicationContext("spring.xml");
    IsolationService2 i2 = applicationContext.getBean("i2", IsolationService2.class);
    Account act = new Account("act-004", 1000.0);
    i2.save(act);
}
```

通过执行结果可以清晰的看出隔离级别不同，执行效果不同。

#### 事务超时

代码如下：

```java
@Transactional(timeout = 10)
```

以上代码表示设置事务的超时时间为10秒。

**<font style="color:#E8323C;">表示超过10秒如果该事务中所有的DML语句还没有执行完毕的话，最终结果会选择回滚。</font>**

默认值-1，表示没有时间限制。

```java
@Service("i2")
public class IsolationService2 {

    @Autowired
    private AccountMapper accountMapper;

    @Transactional(timeout = 10)
    public void save(Account account) {
        accountMapper.insert(account);
        try {
            Thread.sleep(1000 * 20);
            // 注意，数据库操作会触发事务的超时检查，而纯Java代码不会触发超时检查。
            // 因此在事务结束之前需要执行一个数据库的操作,CRUD都行。
            accountMapper.selectByActNo("act-001");
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}

```

**<font style="color:#E8323C;"></font>**

#### 只读事务，只是一个标记，并不能够阻止用户写数据，建议在只有查询语句的方法上面标注，可以提高效率

```java
@Transactional(readOnly = true)
```

\*\*面试题：Spring 的事务如果设置为 \*\*<code>**readOnly=true**</code>**有什么用？**

**<font style="color:rgb(15, 17, 21);">核心答案：</font>**<font style="color:rgb(15, 17, 21);">\
</font><font style="color:rgb(15, 17, 21);">“设置</font><font style="color:rgb(15, 17, 21);"> </font><code><font style="color:rgb(15, 17, 21);background-color:rgb(235, 238, 242);">readOnly=true</font></code><font style="color:rgb(15, 17, 21);"> </font><font style="color:rgb(15, 17, 21);">主要有两个核心作用：第一是为了</font>**<font style="color:rgb(15, 17, 21);">性能优化</font>**<font style="color:rgb(15, 17, 21);">，第二是为了</font>**<font style="color:rgb(15, 17, 21);">声明代码意图</font>**<font style="color:rgb(15, 17, 21);">。”</font>

**<font style="color:rgb(15, 17, 21);">分点阐述：</font>**

1. **<font style="color:rgb(15, 17, 21);">性能优化（最主要）：</font>**<font style="color:rgb(15, 17, 21);">\
   </font><font style="color:rgb(15, 17, 21);">“它是一个给数据库和ORM框架的</font>**<font style="color:rgb(15, 17, 21);">优化提示</font>**<font style="color:rgb(15, 17, 21);">。特别是对于Hibernate/JPA，它可以</font>**<font style="color:rgb(15, 17, 21);">跳过事务提交时的脏检查</font>**<font style="color:rgb(15, 17, 21);">，因为框架知道不会有数据更新，这能节省大量CPU资源。”</font>
2. **<font style="color:rgb(15, 17, 21);">声明意图与规范：</font>**<font style="color:rgb(15, 17, 21);">\
   </font><font style="color:rgb(15, 17, 21);">“它在代码层面清晰地标明了这是一个</font>**<font style="color:rgb(15, 17, 21);">只读查询方法</font>**<font style="color:rgb(15, 17, 21);">，增强了可读性。同时，它也能在数据库读写分离的架构中，作为路由信号，</font>**<font style="color:rgb(15, 17, 21);">将查询操作自动指向从库</font>**<font style="color:rgb(15, 17, 21);">，减轻主库压力。”</font>

**<font style="color:rgb(15, 17, 21);">如果被追问“写了数据会怎样”：</font>**<font style="color:rgb(15, 17, 21);">\
</font><font style="color:rgb(15, 17, 21);">“需要特别注意的是，它通常是一个</font>**<font style="color:rgb(15, 17, 21);">提示而非强制约束</font>**<font style="color:rgb(15, 17, 21);">。在大多数情况下，误操作写数据依然会成功。但有些平台，比如Hibernate，可能会在提交时抛出异常。所以，我们不能依赖它来防止写操作，而应把它当作一种性能和规范上的最佳实践。”</font>

**<font style="color:rgb(15, 17, 21);">总结（一句话收尾）：</font>**
所以，在我的项目中，我们会强制要求**所有纯查询方法都加上@Transactional(readOnly = true)**，这既是为了性能，也是为了代码的清晰和规范。

#### 设置事务的异常回滚规则

**核心机制：**\
在Spring框架的`@Transactional`注解中，事务回滚的默认行为是：

* **默认回滚**：遇到**运行时异常**（`RuntimeException`及其子类）和**错误**（`Error`及其子类）时，事务会自动回滚。
* **默认不回滚**：遇到**受检异常**（Checked Exception，即编译时异常），事务默认不会回滚。

**1. 设置特定异常触发回滚**

可以通过`rollbackFor`属性来覆盖默认规则，指定哪些异常（包括原本默认不回滚的受检异常）发生时也触发回滚。

```java
// 示例1：任何异常（包括所有运行时异常和受检异常）发生都回滚
@Transactional(rollbackFor = Exception.class)

// 示例2：发生IOException（受检异常）或任何运行时异常时，都触发回滚
@Transactional(rollbackFor = IOException.class)
```

**2. 设置特定异常不触发回滚**

可以通过`noRollbackFor`属性来指定即使发生了某些默认会回滚的异常（如运行时异常），事务也不回滚。

```java
// 示例：发生NullPointerException（运行时异常）时不回滚，但发生其他运行时异常或已配置的受检异常时仍会回滚。
@Transactional(noRollbackFor = NullPointerException.class)
```

**关键提醒：**

* `rollbackFor` 用于 **扩展** 回滚的异常范围。
* `noRollbackFor` 用于 **缩小** 回滚的异常范围。

# 事务传播行为演练

## 1.还是011项目，新建2个类MyService1然后创建一个MyService2类

![image-20261202115406799](./note14-Spring对事务的支持.assets/image-20261202115406799.png)

## 2.给MyService1类添加@Service注解，创建一个save方法添加@Transactional注解，设置propagation属性为REQUIRED，然后利用@Autowired注入一个AccountMapper的实例，在里面调用他的insert方法，注意此时这个方法还没有创建

![image-20261202115655920](./note14-Spring对事务的支持.assets/image-20261202115655920.png)

## 3.此时我们需要在AccountMapper中创建这个insert方法

![image-20261202115753561](./note14-Spring对事务的支持.assets/image-20261202115753561.png)

## 4.然后需要在mapper.xml文件里面创建这个接口对应的sql标签

![image-20261202121058495](./note14-Spring对事务的支持.assets/image-20261202121058495.png)

## 5.在这个insert标签里面写sql语句

![image-20261202122130237](./note14-Spring对事务的支持.assets/image-20261202122130237.png)

## 6.我们把MyService1的代码复制一下粘贴到MyService2中，修改一下@Transactional的propagation属性的值

![image-20261202122753789](./note14-Spring对事务的支持.assets/image-20261202122753789.png)

## 7.然后我们修改一下MyService1的代码，在里面注入一个MyService2的对象，在MyService1的save方法中除了保存数据，还会调用MyService2的对象save方法保存数据，我们把代码用try...catch包裹起来

![image-20261202124256211](./note14-Spring对事务的支持.assets/image-20261202124256211.png)

### 注意：此时两个类的Transactional的propagation参数的值都是Propagation.REQUIRED

## 8.此时是没有问题的，

![image-20261202124542801](./note14-Spring对事务的支持.assets/image-20261202124542801.png)

## 我们来写一个测试代码，顺利通过

![image-20261202124605264](./note14-Spring对事务的支持.assets/image-20261202124605264.png)

## 9.查看数据库，的确创建了2个账户

![image-20261202124836669](./note14-Spring对事务的支持.assets/image-20261202124836669.png)

## 10.现在，我们把那两个新账户删除，

![image-20261202125041931](./note14-Spring对事务的支持.assets/image-20261202125041931.png)

## 在MyService2的save方法里面我们认为的制造一个异常

![image-20261202123744937](./note14-Spring对事务的支持.assets/image-20261202123744937.png)

## 11.然后执行测试代码，就会抛异常

![image-20261202125436146](./note14-Spring对事务的支持.assets/image-20261202125436146.png)

## 12.此时刷新数据库，发现没有创建任何账户，说明这两个方法现在在同一个事务里面，一个失败，另一个也会失败，即使MyService1里面的方法没有问题。

![image-20261202125554458](./note14-Spring对事务的支持.assets/image-20261202125554458.png)

## 13.我们把MyService2类里面的方法的Transactional注解的propagation参数的值改为Propagation.REQUIRES_NEW

![image-20261202130404558](./note14-Spring对事务的支持.assets/image-20261202130404558.png)

## 14.先注释掉异常代码，

![image-20261202130548688](./note14-Spring对事务的支持.assets/image-20261202130548688.png)

## 15.此时程序是能够正常执行的

![image-20261202130702351](./note14-Spring对事务的支持.assets/image-20261202130702351.png)

![image-20261202130734146](./note14-Spring对事务的支持.assets/image-20261202130734146.png)

## 16.然后我们再把这两条记录删除

![image-20261202130849728](./note14-Spring对事务的支持.assets/image-20261202130849728.png)

## 17.放开MyService2里面的异常代码，此时测试仍然通过

![image-20261202131258126](./note14-Spring对事务的支持.assets/image-20261202131258126.png)

## 18不过只有003账户创建成功，因为Propagation.REQUIRES_NEW的运行机制是一个事务有问题不会影响另外一个事务

![image-20261202131413326](./note14-Spring对事务的支持.assets/image-20261202131413326.png)

### 注意，在设计开发中只需要使用默认的REQUIRED，所以一般我们不需要去设置propagation，就使用默认值

# 事务隔离级别演练

## 1.新建一个IsolationService1类，设置事务的隔离级别为Isolation.READ_UNCOMMITTED，在里面有一个getAccount方法，调用mapper接口的selectByActNo获取一个账户并且返回

![image-20261202150317177](./note14-Spring对事务的支持.assets/image-20261202150317177.png)

## 2.然后我们新建一个IsolationService2类，在这里类里面调用mapper接口的insert方法保存账户。这里不配置事务隔离级别，也就是使用默认值，然后我们故意制造一个模拟的网络延迟

![image-20261202151446955](./note14-Spring对事务的支持.assets/image-20261202151446955.png)

## 3.因为我们的IsolationService1的方法设置了读取未提交级别，我们来看看它能否获取到IsolationService2没有提交的数据，注意，这里需要运行2个测试程序一个保存，一个读取，先执行保存的测试代码，这里会延迟20秒，我们马上运行读取代码

![image-20261202152309239](./note14-Spring对事务的支持.assets/image-20261202152309239.png)

### 读取可以获取到数据

![image-20261202152433639](./note14-Spring对事务的支持.assets/image-20261202152433639.png)

## 4.我们把IsolationService1的方法发事务隔离级别改为读取提交的，

![image-20261202152733867](./note14-Spring对事务的支持.assets/image-20261202152733867.png)

## 5.先从数据库里面删除这个新账号

![image-20261202160914994](./note14-Spring对事务的支持.assets/image-20261202160914994.png)

## 运行测试代码4后马上运行测试代码3，此时在test4测试代码结束之前就拿不到数据

![image-20261202161019987](./note14-Spring对事务的支持.assets/image-20261202161019987.png)

## 6.在测试4完成后，我们再来获取数据，就可以获取到

![image-20261202161239484](./note14-Spring对事务的支持.assets/image-20261202161239484.png)

# 事务超时演练

## 这里我们演示超过10秒如果该事务中所有的DML语句还没有执行完毕的话，最终结果会选择回滚

## 1.还是上面的项目，我们在IsolationService2的Transactional注解里面设置timeout=10，表示10秒以后就是超时，会引发回滚，即使已经成功了也会回滚，还有一点，纯java代码导致的延迟不会触发注解的timeout检查，需要再执行一条sql语句才会触发

![image-20261202162630225](./note14-Spring对事务的支持.assets/image-20261202162630225.png)

## 2.把数据库中的新账号删除

![image-20261202162943135](./note14-Spring对事务的支持.assets/image-20261202162943135.png)

## 3.此时只需要运行测试4代码，发现不通过

![image-20261202163239566](./note14-Spring对事务的支持.assets/image-20261202163239566.png)

### 数据库里面有没有新增记录

![image-20261202163319290](./note14-Spring对事务的支持.assets/image-20261202163319290.png)

### 先是创建成功了，然后超时回滚了，所以最终还是没有增加新账户

## 4.如果我们把最后那条数据库操作语句注释了，

![image-20261202163802586](./note14-Spring对事务的支持.assets/image-20261202163802586.png)

## 5.再运行测试04代码的不会触发超时的，也就是会新增账户

![image-20261202163936935](./note14-Spring对事务的支持.assets/image-20261202163936935.png)

![image-20261202163951388](./note14-Spring对事务的支持.assets/image-20261202163951388.png)

# 关于只读事务

## 只读事务，只是一个标记，并不能够阻止用户写数据成功，用户仍然能够写入数据，建议在只有查询语句的方法上面标注，可以提高效率。建议不要在有增删改操作的方法中添加这个注解参数。以免引起问题。

# 关于事务的异常回滚规则（参考上面的笔记）

Spring 的 `@Transactional` 注解**默认只在遇到未捕获的 `RuntimeException`（运行时异常）及其子类，以及 `Error` 及其子类时触发事务回滚**；遇到受检异常（Checked Exception，如 `IOException`、`SQLException` 等）默认不会回滚。

核心规则

- **会默认回滚的异常**：`RuntimeException` 及其子类、`Error` 及其子类。
- **默认不回滚的异常**：`Exception` 中除 `RuntimeException` 外的受检异常。
- **异常被吞掉不回滚**：方法内部用 `try-catch` 捕获异常后没有重新抛出，事务代理感知不到异常，默认不会回滚。

常见用法与配置示例

- **让受检异常也回滚**：通过 `rollbackFor` 指定异常类，常见写法是 `@Transactional(rollbackFor = Exception.class)` 或 `@Transactional(rollbackFor = Throwable.class)`。
- **排查与实践细节**：可参考 [Spring `@Transactional`默认回滚机制与异常处理](https://www.google.com/goto?url=CAESZAHEIkXXnoIjQDxc5YE_UWJWyFk1j1Wa08M66Jj52mDMxkbeDvTOqH3R2RQpXgpggDM3lSQSFE9rOOCHecXK71ItOHdyf8D8Ep-AKPNoE4cFVrvjp6YxP9yb77ahfk00cJs4jCQ) 或 [Spring `@Transactional` 详解](https://www.google.com/goto?url=CAESfwHEIkXXbYaTk7s2nWDXGts8g_vsTeYYK3GQvZAGnMR_N2lCA4zZNAZQc4svmkIZ1c7G7pKkQOg2YVHhbOb3IU6r6omqBwZyiZE_beDncojltPIaPEgKWbW6ySaF6kuRzqjaKDCrvd7E2ZD2Z6S--cnRKbvSi7BNaaw2REbgHeM) 了解配置与嵌套调用细节。

# 扩展：java都有哪些常见的编译时异常

Java 中的**编译时异常**（也叫**受检异常 / Checked Exception**）指的是继承自 `Exception` 但**不是** `RuntimeException` 及其子类的异常。编译器会强制要求你用 `try...catch` 捕获或用 `throws` 声明抛出，否则无法通过编译。

常见的编译时异常包括：

- **`IOException`**：输入输出异常，处理文件读写、网络通信等操作时很常见。
- **`FileNotFoundException`**：文件未找到异常（`IOException` 的子类），尝试打开不存在或不可访问的文件时触发。
- **`EOFException`**：文件或流意外到达末尾异常（`IOException` 的子类），读取数据时提前遇到结束符时触发。
- **`SQLException`**：数据库访问异常，执行 JDBC 查询、连接数据库出错时抛出。
- **`ClassNotFoundException`**：类未找到异常，使用 `Class.forName()` 等按名称加载类但找不到对应类定义时触发。
- **`InterruptedException`**：线程中断异常，线程处于等待、休眠或阻塞状态（如 `Thread.sleep()`、`Object.wait()`）时被其他线程中断抛出。
- **`ParseException`**：解析异常，常见于字符串转日期（如 `SimpleDateFormat.parse()`）格式不匹配时。
- **`CloneNotSupportedException`**：不支持克隆异常，调用未实现 `Cloneable` 接口对象的 `clone()` 方法时抛出。 [[1](https://www.google.com/goto?url=CAESaAHEIkXXRTppjfTFD3a43HF-I21ciTohv9qZbGz_fte-puDgCHnS-37PZ03_trgViyKacHCjVDhF2QNgVHkzEpybqWqxDREQoF-fSHFlZXwg4a2mg8lCi7hkSyYHVm9YzUp1QdCBGk2R), [2](https://www.google.com/goto?url=CAEScwHEIkXX9rl6EYAst6rOOpXAlzuMCJcW8geK4UC8mtwZCAL9GMg9RNnAq0s5T96pU-vPv8l-BPkzLTLZ3t5RNu_VsOXIvtazEnrz7HP4wIMVTq4tXdqLyRAZtiBp7zFjTzwu8oYvbZHTCreGAKAwTYc-cKA), [3](https://www.google.com/goto?url=CAESeQHEIkXXgCiY7mt3VapFT1jj4v8zeJ1moHBuS59zpNaXm21qF41MlxlG1mFTFagDi0ZoWrbWGWF7CWOv5jGhypCXSta0QBCngHDqObgeaKvo2Ui3zjMTJLElTSmZRrhtpdnFJnIileneAru6PcyXgz9SBkVb5ZwqlWk)]
- SocketException
- ReflectiveOperationException
- IOException
- UnsupportedEncodingException

想深入看概念和分类规则，可以参考[廖雪峰 Java 教程中的异常说明](https://www.google.com/goto?url=CAESfgHEIkXXgyJs-NfF2NcvZQtQsqIKXzOsg3PNUd56EnCzJjIU2MrYLna993xSyR8jAS0Ww-w5mVtIKQSfSYRqm7cAGufGwrv-BxXHFD_ZLM3N28GdyGVbj7iksJ9BgzJFQtHVcd7rJ-wmj5CRHVYRS3SzMilqC4JRW2mq4YJS8A)；想看更多具体例子的处理方式，可以浏览 [CSDN 博客的常见编译时异常整理](https://www.google.com/goto?url=CAEScwHEIkXX9rl6EYAst6rOOpXAlzuMCJcW8geK4UC8mtwZCAL9GMg9RNnAq0s5T96pU-vPv8l-BPkzLTLZ3t5RNu_VsOXIvtazEnrz7HP4wIMVTq4tXdqLyRAZtiBp7zFjTzwu8oYvbZHTCreGAKAwTYc-cKA)

# 扩展：java都有哪些运行时异常

- **`NullPointerException`（空指针异常）**：在值为 `null` 的对象引用上调用方法或访问字段。
- **`IndexOutOfBoundsException`（索引越界异常）**：访问数组、字符串或集合时索引超出合法范围（常见子类包括 `ArrayIndexOutOfBoundsException`、`StringIndexOutOfBoundsException`）。
- **`ClassCastException`（类型转换异常）**：试图将对象强制转换为不是其实例的子类。
- **`IllegalArgumentException`（非法参数异常）**：向方法传入了不合法或不合适的参数（常见子类包括 `NumberFormatException`，如将非数字字符串转为数值）。
- **`IllegalStateException`（非法状态异常）**：在环境或对象处于不适当的状态时调用了方法。
- **`ArithmeticException`（算术异常）**：出现不合法的算术条件，例如整数除以零。
- **`ArrayStoreException`（数组存储异常）**：试图将错误类型的对象存入指定类型的数组中。
- **`UnsupportedOperationException`（不支持操作异常）**：对象不支持所请求的特定操作（常见于只读集合修改等场景）。
- **`ConcurrentModificationException`（并发修改异常）**：在迭代集合的同时以非安全方式修改了集合结构。
- **`SecurityException`（安全异常）**：由安全管理器抛出，表示违反了安全策略。
