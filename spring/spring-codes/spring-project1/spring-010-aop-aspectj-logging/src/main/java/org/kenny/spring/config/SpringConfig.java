package org.kenny.spring.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@Configuration
@ComponentScan("org.kenny.spring")
@EnableAspectJAutoProxy(proxyTargetClass = true) //true表示使用CGLIB动态代理，false表示使用JDK动态代理
public class SpringConfig {
}
