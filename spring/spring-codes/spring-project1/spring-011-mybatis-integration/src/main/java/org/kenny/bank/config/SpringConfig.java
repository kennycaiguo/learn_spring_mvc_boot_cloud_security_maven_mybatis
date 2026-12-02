package org.kenny.bank.config;

import com.zaxxer.hikari.HikariDataSource;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.interceptor.TransactionInterceptor;

import javax.sql.DataSource;

@Configuration
@ComponentScan("org.kenny.bank")
@EnableAspectJAutoProxy(proxyTargetClass = true) //开启CGLIB动态代理
@PropertySource("classpath:application.properties") //引入外部配置文件
@MapperScan("org.kenny.bank.mapper") //设置扫描mapper的包，这个其实是一个数组，不过此时我们只有一个包需要扫描
@EnableTransactionManagement  //开启事务的注解支持，开启之后@Transactional才起作用
public class SpringConfig {
    //配置数据源
    @Bean
    public DataSource dataSource(
            @Value("${mybatis.data.source.driver}")
            String driverClassName,
            @Value("${mybatis.data.source.url}")
            String url,
            @Value("${mybatis.data.source.user}")
            String user,
            @Value("${mybatis.data.source.password}")
            String pwd

    ) {
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setDriverClassName(driverClassName);
        dataSource.setJdbcUrl(url);
        dataSource.setUsername(user);
        dataSource.setPassword(pwd);
        return  dataSource;
    }
   //配置sqlSessionFactory的bean，参数dataSource在上面语句创建了，会自动注入
   @Bean
   public SqlSessionFactoryBean sqlSessionFactoryBean(
           @Value("${mybatis.config.location}")
           String configLocation,
           DataSource dataSource,
           @Value("${mybatis.type.aliases.package}")
           String typeAliasesPackage
       ) {
       SqlSessionFactoryBean sqlSessionFactoryBean = new SqlSessionFactoryBean();
       sqlSessionFactoryBean.setConfigLocation(new ClassPathResource(configLocation)); //设置配置文件的位置
       sqlSessionFactoryBean.setDataSource(dataSource); //设置数据源
       sqlSessionFactoryBean.setTypeAliasesPackage(typeAliasesPackage);//配置类型别名
       return sqlSessionFactoryBean;
   }

   //配置事务管理器
   @Bean
   public DataSourceTransactionManager dataSourceTransactionManager(DataSource dataSource){
       DataSourceTransactionManager dataSourceTransactionManager=new DataSourceTransactionManager();
       dataSourceTransactionManager.setDataSource(dataSource);
       return dataSourceTransactionManager;
   }




}
