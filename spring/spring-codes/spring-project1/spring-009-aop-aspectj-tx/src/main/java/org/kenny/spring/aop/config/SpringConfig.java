package org.kenny.spring.aop.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@Configuration
@ComponentScan("org.kenny.spring.aop")
@EnableAspectJAutoProxy(proxyTargetClass = true)
public class SpringConfig {
}
