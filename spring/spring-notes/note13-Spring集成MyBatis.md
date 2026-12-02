# Spring集成MyBatis

## 1.实现步骤

* 第一步：准备数据库表
  * 使用t_act表（账户表）
* 第二步：IDEA中创建一个模块，并引入依赖
  * spring-context
  * spring-jdbc
  * mysql驱动
  * mybatis
  * mybatis-spring：**<font style="color:#E8323C;">mybatis提供的与spring框架集成的依赖</font>**
  * HikariCP（连接池）
  * Lombok
  * junit5
* 第三步：基于三层架构实现，所以提前创建好所有的包
  * com.jkweilai.bank.mapper
  * com.jkweilai.bank.service
  * com.jkweilai.bank.service.impl
  * com.jkweilai.bank.entity
* 第四步：编写entity
  * Account，提供属性，使用 lombok 注解标注。
* 第五步：编写mapper接口
  * AccountMapper接口，定义方法
* 第六步：编写mapper配置文件
  * 在配置文件中配置命名空间，以及每一个方法对应的sql。
* 第七步：编写service接口和service接口实现类
  * AccountService
  * AccountServiceImpl
* 第八步：编写jdbc.properties配置文件
  * 数据库连接池相关信息
* 第九步：编写spring.xml配置文件（**当然：配置文件也可以采用配置类完成**）
  * 组件扫描
  * 引入外部的属性文件
  * 数据源
  * SqlSessionFactoryBean配置
    * 注入数据源
    * 指定别名包
    * mybatis 配置（settings）：下划线转驼峰、开启日志打印器等
  * Mapper扫描配置器
    * 指定扫描的包
  * 事务管理器DataSourceTransactionManager
    * 注入数据源
  * 启用事务注解
    * 注入事务管理器
* 第十步：编写测试程序，并添加事务，进行测试

## 2.具体实现

### 第一步：准备数据库表

```sql
DROP TABLE IF EXISTS `t_act`;
CREATE TABLE `t_act`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `act_no` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `balance` decimal(10, 2) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

INSERT INTO `t_act` VALUES (1, 'act-001', 50000.00);
INSERT INTO `t_act` VALUES (2, 'act-002', 0.00);
```

### 第二步：IDEA中创建一个模块，并引入依赖

```xml
<dependencies>
    <!--spring context-->
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-context</artifactId>
        <version>6.2.13</version>
    </dependency>
    <!--spring jdbc-->
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-jdbc</artifactId>
        <version>6.2.13</version>
    </dependency>
    <!--mysql驱动-->
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
        <version>8.4.0</version>
    </dependency>
    <!--mybatis依赖-->
    <dependency>
        <groupId>org.mybatis</groupId>
        <artifactId>mybatis</artifactId>
        <version>3.5.16</version>
    </dependency>
    <!--mybatis和spring集成的依赖-->
    <dependency>
        <groupId>org.mybatis</groupId>
        <artifactId>mybatis-spring</artifactId>
        <version>3.0.4</version>
    </dependency>
    <!--HikariCP连接池的依赖-->
    <dependency>
        <groupId>com.zaxxer</groupId>
        <artifactId>HikariCP</artifactId>
        <version>7.0.2</version>
    </dependency>
    <dependency>
       <groupId>org.springframework</groupId>
       <artifactId>spring-aspects</artifactId>
       <version>6.2.13</version>
    </dependency>
    <!--junit的依赖-->
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter-api</artifactId>
        <version>5.11.0</version>
        <scope>test</scope>
    </dependency>
    <!--Lombok-->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <version>1.18.44</version>
     </dependency>
</dependencies>
```

### 第三步：基于三层架构实现，所以提前创建好所有的包

`com.jkweilai.bank.mapper`

`com.jkweilai.bank.entity`

`com.jkweilai.bank.service.impl`

### 第四步：编写 entity

```java
package com.jkweilai.bank.entity;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class Account {
    private Long id;
    private String actNo;
    private BigDecimal balance;
}

```

### 第五步：编写mapper接口

```java
package com.jkweilai.bank.mapper;

import com.jkweilai.bank.entity.Account;

import java.util.List;

public interface AccountMapper {

    /**
     * 修改账户
     * @param account
     * @return
     */
    int update(Account account);

    /**
     * 根据账号查询账户
     * @param actno
     * @return
     */
    Account selectByActno(String actno);
}

```

### 第六步：编写mapper配置文件

一定要注意，在 `resources`目录下新建 `com/jkweilai/bank/mapper`目录时，是斜杠不是点儿。在resources目录下新建。并且要和Mapper接口包对应上。

如果接口叫做AccountMapper，配置文件必须是AccountMapper.xml

```xml
<?xml version="1.0" encoding="UTF-8" ?>
<!DOCTYPE mapper
        PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"
        "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="com.jkweilai.bank.mapper.AccountMapper">
    <update id="update">
        update t_act set balance = #{balance} where actno = #{actno}
    </update>
    <select id="selectByActno" resultType="Account">
        select * from t_act where actno = #{actno}
    </select>
</mapper>
```

### 第七步：编写service接口和service接口实现类

注意编写的service实现类纳入IoC容器管理：

```java
package com.jkweilai.bank.service;

public interface AccountService {
    /**
     * 转账
     * @param fromActno
     * @param toActno
     * @param money
     */
    void transfer(String fromActno, String toActno, double money);
}

```

```java
package com.jkweilai.bank.service.impl;

import com.jkweilai.bank.mapper.AccountMapper;
import com.jkweilai.bank.entity.Account;
import com.jkweilai.bank.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("accountService")
public class AccountServiceImpl implements AccountService {

    @Autowired
    private AccountMapper accountMapper;

    @Override
    @Transactional
    public void transfer(String fromActno, String toActno, double money) {
        Account fromAct = accountMapper.selectByActno(fromActno);
        if (fromAct.getBalance() < money) {
            throw new RuntimeException("余额不足");
        }
        Account toAct = accountMapper.selectByActno(toActno);
        fromAct.setBalance(fromAct.getBalance() - money);
        toAct.setBalance(toAct.getBalance() + money);
        int count = accountMapper.update(fromAct);
        count += accountMapper.update(toAct);
        if (count != 2) {
            throw new RuntimeException("转账失败");
        }
    }
}

```

### 第八步：编写jdbc.properties配置文件

放在类的根路径下

```properties
jdbc.driver=com.mysql.cj.jdbc.Driver
jdbc.url=jdbc:mysql://localhost:3306/spring
jdbc.username=root
jdbc.password=123456
```

### 第九步：编写spring.xml配置文件

**<font style="color:#E8323C;">注意：当你在spring.xml文件中直接写标签内容时，IDEA会自动给你添加命名空间</font>**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
       xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
       xmlns:context="http://www.springframework.org/schema/context" xmlns:tx="http://www.springframework.org/schema/tx"
       xsi:schemaLocation="http://www.springframework.org/schema/beans http://www.springframework.org/schema/beans/spring-beans.xsd http://www.springframework.org/schema/context https://www.springframework.org/schema/context/spring-context.xsd http://www.springframework.org/schema/tx http://www.springframework.org/schema/tx/spring-tx.xsd">
  
    <!--组件扫描-->
    <context:component-scan base-package="com.jkweilai.bank"/>
  
    <!--外部属性配置文件-->
    <context:property-placeholder location="jdbc.properties"/>

    <!--数据源-->
    <bean id="dataSource" class="com.zaxxer.hikari.HikariDataSource">
        <property name="driverClassName" value="${jdbc.driver}"/>
        <property name="jdbcUrl" value="${jdbc.url}"/>
        <property name="username" value="${jdbc.username}"/>
        <property name="password" value="${jdbc.password}"/>
    </bean>

    <!--SqlSessionFactoryBean：spring启动时它负责解析配置，创建全局唯一的SqlSessionFactory对象。-->
    <bean class="org.mybatis.spring.SqlSessionFactoryBean">
        <!--注入数据源-->
        <property name="dataSource" ref="dataSource"/>
        <!--起别名-->
        <property name="typeAliasesPackage" value="com.jkweilai.bank.entity"/>
        <!--mybatis的settings配置-->
        <property name="configuration">
            <bean class="org.apache.ibatis.session.Configuration">
                <!--下划线转驼峰-->
                <property name="mapUnderscoreToCamelCase" value="true"></property>
                <!--开始日志打印器-->
                <property name="logImpl" value="org.apache.ibatis.logging.stdout.StdOutImpl"></property>
            </bean>
        </property>
    </bean>

    <!--Mapper扫描器：注意SqlMapper.xml文件的位置和名字必须与Mapper接口相同-->
    <bean class="org.mybatis.spring.mapper.MapperScannerConfigurer">
        <property name="basePackage" value="com.jkweilai.bank.mapper"/>
    </bean>

    <!--事务管理器-->
    <bean id="txManager" class="org.springframework.jdbc.datasource.DataSourceTransactionManager">
        <property name="dataSource" ref="dataSource"/>
    </bean>

    <!--开启事务注解-->
    <tx:annotation-driven transaction-manager="txManager"/>

</beans>
```

### 第十步：编写测试程序，并添加事务，进行测试

```java
package com.jkweilai.spring.test;

import com.jkweilai.bank.service.AccountService;
import org.junit.Test;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class SMTest {

    @Test
    public void testSM(){
        ApplicationContext applicationContext = new ClassPathXmlApplicationContext("spring.xml");
        AccountService accountService = applicationContext.getBean("accountService", AccountService.class);
        try {
            accountService.transfer("act-001", "act-002", 10000.0);
            System.out.println("转账成功");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("转账失败");
        }
    }

}
```

**<font style="color:#E8323C;">最后大家别忘了测试事务！！！！</font>**

## 3.配置类方式

以上的程序如果换成配置类的方式，代码如下：

```java
package com.jkweilai.bank.config;

import com.zaxxer.hikari.HikariDataSource;
import org.apache.ibatis.logging.stdout.StdOutImpl;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;

@Configuration
@ComponentScan("com.jkweilai.bank")
@PropertySource("classpath:application.properties")
@EnableTransactionManagement
@MapperScan("com.jkweilai.bank.dao")
public class SpringConfiguration {

    @Value("${spring.datasource.driver-class-name}")
    private String driverClassName;
    @Value("${spring.datasource.url}")
    private String jdbcUrl;
    @Value("${spring.datasource.username}")
    private String username;
    @Value("${spring.datasource.password}")
    private String password;
    @Value("${mybatis.type-aliases-package}")
    private String typeAliasesPackage;

    @Bean
    public DataSource dataSource() {
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setDriverClassName(driverClassName);
        dataSource.setJdbcUrl(jdbcUrl);
        dataSource.setUsername(username);
        dataSource.setPassword(password);
        return dataSource;
    }

    @Bean
    public SqlSessionFactoryBean sqlSessionFactoryBean(DataSource dataSource) {
        SqlSessionFactoryBean sqlSessionFactoryBean = new SqlSessionFactoryBean();
        sqlSessionFactoryBean.setDataSource(dataSource);
        sqlSessionFactoryBean.setTypeAliasesPackage(typeAliasesPackage);
        org.apache.ibatis.session.Configuration configuration = new org.apache.ibatis.session.Configuration();
        configuration.setMapUnderscoreToCamelCase(true);
        configuration.setLogImpl(StdOutImpl.class);
        sqlSessionFactoryBean.setConfiguration(configuration);
        return sqlSessionFactoryBean;
    }

    @Bean
    public DataSourceTransactionManager transactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }
}
```

测试程序如下：

```java
package com.jkweilai.bank.test;

import com.jkweilai.bank.config.SpringMyBatisConfig;
import com.jkweilai.bank.service.AccountService;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.math.BigDecimal;

public class BankTest {
    @Test
    public void test(){
        ApplicationContext context = new AnnotationConfigApplicationContext(SpringMyBatisConfig.class);
        AccountService accountService = context.getBean(AccountService.class);
        accountService.transfer("act-001", "act-002", new BigDecimal(10000.0));
    }
}

```

配置文件 `application.properties`如下：

```properties
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.datasource.url=jdbc:mysql://localhost:3306/spring
spring.datasource.username=root
spring.datasource.password=123456
mybatis.type-aliases-package=com.jkweilai.bank.entity
```

## Spring配置文件的import

spring配置文件有多个，并且可以在spring的核心配置文件中使用import进行引入，我们可以将组件扫描单独定义到一个配置文件中，如下：

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
       xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
       xmlns:context="http://www.springframework.org/schema/context"
       xsi:schemaLocation="http://www.springframework.org/schema/beans http://www.springframework.org/schema/beans/spring-beans.xsd http://www.springframework.org/schema/context https://www.springframework.org/schema/context/spring-context.xsd">

    <!--组件扫描-->
    <context:component-scan base-package="com.jkweilai.bank"/>

</beans>
```

然后在核心配置文件中引入：

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
       xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
       xmlns:context="http://www.springframework.org/schema/context" xmlns:tx="http://www.springframework.org/schema/tx"
       xsi:schemaLocation="http://www.springframework.org/schema/beans http://www.springframework.org/schema/beans/spring-beans.xsd http://www.springframework.org/schema/context https://www.springframework.org/schema/context/spring-context.xsd http://www.springframework.org/schema/tx http://www.springframework.org/schema/tx/spring-tx.xsd">

    <!--引入其他的spring配置文件-->
    <import resource="common.xml"/>

</beans>
```

**<font style="color:#F5222D;">注意：在实际开发中，service单独配置到一个文件中，dao单独配置到一个文件中，然后在核心配置文件中引入，养成好习惯。</font>**

# 项目演练spring集成mybatis

## 1.打开数据库工具，这里使用BeeKeeper，创建一个数据库spring，然后新建一个数据表t_act

![image-20261201161358489](./note13-Spring集成MyBatis.assets/image-20261201161358489.png)

## 2.新建一个模块，起名spring-011-mybatis-integration,然后添加相关的依赖（参考上面的笔记）

![image-20261201164440016](./note13-Spring集成MyBatis.assets/image-20261201164440016.png)

## 3.在src/main/java里面创建一个org.kenny.bank包然后给它添加config,service,mapper,entity子包，在config子包里面新建一个SpringConfig类并且添加必要的注解

![image-20261201165204687](./note13-Spring集成MyBatis.assets/image-20261201165204687.png)

## 然后在entity包里面新建一个Account类,添加lombok库里面的@Data注解可以让lombok帮我们生成getter和setter方法

![image-20261201212328480](./note13-Spring集成MyBatis.assets/image-20261201212328480.png)

## 4.在mapper包里面新建一个AccountMapper接口

![image-20261201181412944](./note13-Spring集成MyBatis.assets/image-20261201181412944.png)

## 5.在service包里面新建一个AccountService接口

![image-20261201180300827](./note13-Spring集成MyBatis.assets/image-20261201180300827.png)

## 6.在service包里面新建一个impl子包，在里面新建一个AccountServiceImpl实现类，实现这个方法，注意这里有一个问题，就Autowired无法自动装配，我们等一下会解决这个问题

![image-20261201181540662](./note13-Spring集成MyBatis.assets/image-20261201181540662.png)

## 7.在main/resources文件夹里面新建一个AccountMapper.xml注意必须和mapper接口在同一个目录下面而且文件的基本名和mapper的类名一样

![image-20261201182209478](./note13-Spring集成MyBatis.assets/image-20261201182209478.png)

## 然后把命名空间改为mapper接口的全限定类名

![image-20261201182520185](./note13-Spring集成MyBatis.assets/image-20261201182520185.png)

## 8.回到mapper接口，使用MyBatisX来生成sql语句标签

![image-20261201182636987](./note13-Spring集成MyBatis.assets/image-20261201182636987.png)

![image-20261201182724475](./note13-Spring集成MyBatis.assets/image-20261201182724475.png)

## 9.在main/resources文件夹类名创建一个mybatis-config.xml文件，只保留settings标签和类型别名标签

![image-20261201190021291](./note13-Spring集成MyBatis.assets/image-20261201190021291.png)

## 10.然后我们来编写sql语句

![image-20261201190416307](./note13-Spring集成MyBatis.assets/image-20261201190416307.png)

## 11.在main/resources文件夹里面新建一个application.properties文件，内容如下

![image-20261201192453336](./note13-Spring集成MyBatis.assets/image-20261201192453336.png)

## 12回到SpringConfig类，我们需要给它添加注解开启更多功能，在配置之前我们需要在application.properties文件中添加一个配置，就是mybatis的配置文件名称和类型别名对应的包

![image-20261201200746255](./note13-Spring集成MyBatis.assets/image-20261201200746255.png)

## 13.然后我们来添加配置数据源和sqlSessionFactoryBean

![image-20261201201059004](./note13-Spring集成MyBatis.assets/image-20261201201059004.png)

![image-20261201201118681](./note13-Spring集成MyBatis.assets/image-20261201201118681.png)

## 14.然后我们在SpringConfig中永一个注解来配置mapper扫描

![image-20261201201851035](./note13-Spring集成MyBatis.assets/image-20261201201851035.png)

## 15.配置事务管理器

![image-20261201202238072](./note13-Spring集成MyBatis.assets/image-20261201202238072.png)

## 16还需要开启事务

![image-20261201203112440](./note13-Spring集成MyBatis.assets/image-20261201203112440.png)

## 17.然后我们来测试一下，顺利通过

![image-20261201212405116](./note13-Spring集成MyBatis.assets/image-20261201212405116.png)

## 18.到数据库里面刷新一下，发现的确转账成功

![image-20261201212442409](./note13-Spring集成MyBatis.assets/image-20261201212442409.png)

## 19.我们在AccountServiceImpl的transfer方法模拟一下出现异常

![image-20261201212950186](./note13-Spring集成MyBatis.assets/image-20261201212950186.png)

## 20.运行程序，就会程序异常，此时转出账户的去金额语句扣了，但是转入账户没有加上，事务应该回滚

![image-20261201213112864](./note13-Spring集成MyBatis.assets/image-20261201213112864.png)

## 我们刷新数据库，发现数据没有变化，说明回滚成功

![image-20261201213219119](./note13-Spring集成MyBatis.assets/image-20261201213219119.png)

## 把人造异常代码删除，

![image-20261201213628845](./note13-Spring集成MyBatis.assets/image-20261201213628845.png)

### 此时它运行又正常了

![image-20261201213713133](./note13-Spring集成MyBatis.assets/image-20261201213713133.png)

![image-20261201213727384](./note13-Spring集成MyBatis.assets/image-20261201213727384.png)