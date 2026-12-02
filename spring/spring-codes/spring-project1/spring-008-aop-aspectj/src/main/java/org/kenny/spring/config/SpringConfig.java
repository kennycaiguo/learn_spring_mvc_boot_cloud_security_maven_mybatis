package org.kenny.spring.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@Configuration //把一个类声明为spring的配置类，这个类也是一个bean也需要IoC容器的管理
@ComponentScan("org.kenny.spring") //添加组件扫描功能,需要指定扫描的包
//开启自动代理,并且指明需要代理的是类（CGLIB）而不是接口（JDK），可以根据需要调整
@EnableAspectJAutoProxy(proxyTargetClass = true)
public class SpringConfig {
}
