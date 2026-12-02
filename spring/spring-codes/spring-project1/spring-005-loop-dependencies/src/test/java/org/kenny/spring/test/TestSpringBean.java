package org.kenny.spring.test;

import org.junit.jupiter.api.Test;
import org.kenny.spring.bean.Husband;
import org.kenny.spring.bean.Wife;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;
import org.springframework.context.support.FileSystemXmlApplicationContext;

public class TestSpringBean {
    @Test
    public void test01() {
       //实例化spring容器的上下文对象,通过加载类路径下面的beans.xml配置文件来实现
        ApplicationContext context=new ClassPathXmlApplicationContext("beans.xml");
        Husband husband = context.getBean("husbandBean", Husband.class);
        Wife wife = context.getBean("wifeBean", Wife.class);
        System.out.println(husband);
        System.out.println(wife);
    }
    @Test
    public void test02() {
       //实例化spring容器的上下文对象,通过加载类路径下面的beans.xml配置文件来实现
        ApplicationContext context=new ClassPathXmlApplicationContext("beans2.xml");
        Husband husband = context.getBean("husbandBean", Husband.class);
        Wife wife = context.getBean("wifeBean", Wife.class);
        System.out.println(husband);
        System.out.println(wife);
    }

}
