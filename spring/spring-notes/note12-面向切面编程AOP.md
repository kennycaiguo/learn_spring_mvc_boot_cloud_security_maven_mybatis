# 面向切面编程AOP

IoC使软件组件松耦合。AOP让你能够捕捉系统中经常使用的功能，把它转化成组件。

AOP（Aspect Oriented Programming）：面向切面编程，面向方面编程。（AOP是一种编程技术）

AOP是对OOP的补充延伸。

AOP底层使用的就是动态代理来实现的。

Spring的AOP使用的动态代理是：JDK动态代理 + CGLIB动态代理技术。Spring在这两种动态代理中灵活切换，如果是代理接口，会默认使用JDK动态代理，如果要代理某个类，这个类没有实现接口，就会切换使用CGLIB。当然，你也可以强制通过一些配置让Spring只使用CGLIB。

## 1.AOP介绍

一般一个系统当中都会有一些系统服务，例如：日志、事务管理、安全等。这些系统服务被称为：**<font style="color:#E8323C;">交叉业务</font>**

这些\*\*<font style="color:#E8323C;">交叉业务</font>\*\*几乎是通用的，不管你是做银行账户转账，还是删除用户数据。日志、事务管理、安全，这些都是需要做的。

如果在每一个业务处理过程当中，都掺杂这些交叉业务代码进去的话，存在两方面问题：

* 第一：交叉业务代码在多个业务流程中反复出现，显然这个交叉业务代码没有得到复用。并且修改这些交叉业务代码的话，需要修改多处。
* 第二：程序员无法专注核心业务代码的编写，在编写核心业务代码的同时还需要处理这些交叉业务。

使用AOP可以很轻松的解决以上问题。

请看下图，可以帮助你快速理解AOP的思想：

![1665732609757-d8ae52ba-915e-49cf-9ef4-c7bcada0d601.png](./note12-面向切面编程AOP.assets/1665732609757-d8ae52ba-915e-49cf-9ef4-c7bcada0d601-952518.png)

**<font style="color:#E8323C;">用一句话总结AOP：将与核心业务无关的代码独立的抽取出来，形成一个独立的组件，然后以横向交叉的方式应用到业务流程当中的过程被称为AOP。</font>**

**<font style="color:#E8323C;">AOP的优点：</font>**

* **<font style="color:#E8323C;">第一：代码复用性增强。</font>**
* **<font style="color:#E8323C;">第二：代码易维护。</font>**
* **<font style="color:#E8323C;">第三：使开发者更关注业务逻辑。</font>**

**<font style="color:#E8323C;"></font>**

## 2.AOP的七大术语

```java
public class UserService{
    public void do1(){
        System.out.println("do 1");
    }
    public void do2(){
        System.out.println("do 2");
    }
    public void do3(){
        System.out.println("do 3");
    }
    public void do4(){
        System.out.println("do 4");
    }
    public void do5(){
        System.out.println("do 5");
    }
    // 核心业务方法
    public void service(){
        do1();
        do2();
        do3();
        do5();
    }
}
```

* **<font style="color:rgb(15, 17, 21);">连接点 Joinpoint</font>**<font style="color:rgb(15, 17, 21);">：程序执行过程中可以插入切面的具体位置（如方法执行前、方法正常返回后、方法抛出异常时、方法最终结束时等）</font>
* **<font style="color:rgb(15, 17, 21);">切点 Pointcut</font>**<font style="color:rgb(15, 17, 21);">：</font>**<font style="color:rgb(15, 17, 21);">切点本质上就是一个"位置表达式"</font>**<font style="color:rgb(15, 17, 21);">，用来精确指定在哪些连接点织入切面</font>
* **<font style="color:rgb(15, 17, 21);">通知 Advice</font>**<font style="color:rgb(15, 17, 21);">：在切点处执行的增强逻辑代码</font>，通知有**前置通知**，**后置通知**，**环绕通知**，**异常通知**和**返回通知**5类
* **<font style="color:rgb(15, 17, 21);">切面 Aspect</font>**<font style="color:rgb(15, 17, 21);">：切点 + 通知</font>
* **<font style="color:rgb(15, 17, 21);">织入 Weaving</font>**<font style="color:rgb(15, 17, 21);">：将切面应用到目标对象的过程</font>
* **<font style="color:rgb(15, 17, 21);">代理对象 Proxy</font>**<font style="color:rgb(15, 17, 21);">：被增强后产生的对象</font>
* **<font style="color:rgb(15, 17, 21);">目标对象 Target</font>**<font style="color:rgb(15, 17, 21);">：原始的需要被增强的对象</font>

## 3.切点表达式

切点表达式用来定义通知（Advice）往哪些方法上切入。

切入点表达式语法格式：

```plain
execution([访问控制权限修饰符] 返回值类型 [全限定类名]方法名(形式参数列表) [异常])
```

**访问控制权限修饰符：**

* 可选项。
* <font style="color:rgb(15, 17, 21);">没写时会匹配</font>**<font style="color:rgb(15, 17, 21);">所有访问权限</font>**<font style="color:rgb(15, 17, 21);">的方法</font>。
* 写public就表示只包括公开的方法。

**返回值类型：**

* 必填项。
* `*` 表示返回值类型任意。

**全限定类名：**

* 可选项。
* <font style="color:rgb(15, 17, 21);">在类路径中，</font><code><font style="color:rgb(15, 17, 21);">..</font></code><font style="color:rgb(15, 17, 21);"> 表示</font>**<font style="color:rgb(15, 17, 21);">当前包及其所有子包</font>**
* 省略时表示所有的类。

**方法名：**

* 必填项。
* `*` 表示所有方法。
* `set*` 表示所有的set方法。

**形式参数列表：**

* 必填项
* <code><font style="color:rgb(15, 17, 21);background-color:rgb(235, 238, 242);">()</font></code><font style="color:rgb(15, 17, 21);"> </font><font style="color:rgb(15, 17, 21);">- 无参数方法</font>
* <code><font style="color:rgb(15, 17, 21);background-color:rgb(235, 238, 242);">(..)</font></code><font style="color:rgb(15, 17, 21);"> </font><font style="color:rgb(15, 17, 21);">- 任意参数（0个或多个）</font>
* <code><font style="color:rgb(15, 17, 21);background-color:rgb(235, 238, 242);">(*)</font></code><font style="color:rgb(15, 17, 21);"> </font><font style="color:rgb(15, 17, 21);">- 恰好一个参数，类型任意</font>
* <code><font style="color:rgb(15, 17, 21);background-color:rgb(235, 238, 242);">(String)</font></code><font style="color:rgb(15, 17, 21);"> </font><font style="color:rgb(15, 17, 21);">- 恰好一个String类型参数</font>
* <code><font style="color:rgb(15, 17, 21);background-color:rgb(235, 238, 242);">(String, *)</font></code><font style="color:rgb(15, 17, 21);"> - 恰好两个参数，第一个是String，第二个任意</font>
* <code><font style="color:rgb(15, 17, 21);background-color:rgb(235, 238, 242);">(*, String)</font></code><font style="color:rgb(15, 17, 21);"> - 恰好两个参数，第二个是String，第一个任意</font>

**异常：**

* 可选项。
* 省略时表示任意异常类型。

**理解以下的切点表达式：**

```java
execution(public * com.jkweilai.mall.service.*.delete*(..))
```

* <code>**<font style="color:rgb(15, 17, 21);background-color:rgb(235, 238, 242);">public</font>**</code><font style="color:rgb(15, 17, 21);">：只匹配public方法</font>
* <code>**<font style="color:rgb(15, 17, 21);background-color:rgb(235, 238, 242);">*</font>**</code><font style="color:rgb(15, 17, 21);">：返回值类型任意</font>
* <code>**<font style="color:rgb(15, 17, 21);background-color:rgb(235, 238, 242);">com.jkweilai.mall.service.*</font>**</code><font style="color:rgb(15, 17, 21);">：</font><code><font style="color:rgb(15, 17, 21);background-color:rgb(235, 238, 242);">com.jkweilai.mall.service</font></code><font style="color:rgb(15, 17, 21);">包下的</font>**<font style="color:rgb(15, 17, 21);">直接子类</font>**<font style="color:rgb(15, 17, 21);">（不包含子包）</font>
* <code>**<font style="color:rgb(15, 17, 21);background-color:rgb(235, 238, 242);">delete*</font>**</code><font style="color:rgb(15, 17, 21);">：方法名以</font><code><font style="color:rgb(15, 17, 21);background-color:rgb(235, 238, 242);">delete</font></code><font style="color:rgb(15, 17, 21);">开头</font>
* <code>**<font style="color:rgb(15, 17, 21);background-color:rgb(235, 238, 242);">(..)</font>**</code><font style="color:rgb(15, 17, 21);">：参数任意（0个或多个）</font>

<font style="color:rgb(15, 17, 21);"></font>

```java
execution(* com.jkweilai.mall..*(..))
```

* <code>**<font style="color:rgb(15, 17, 21);background-color:rgb(235, 238, 242);">*</font>**</code><font style="color:rgb(15, 17, 21);">：返回值类型任意</font>
* <code>**<font style="color:rgb(15, 17, 21);background-color:rgb(235, 238, 242);">com.jkweilai.mall..</font>**</code><font style="color:rgb(15, 17, 21);">：</font><code><font style="color:rgb(15, 17, 21);background-color:rgb(235, 238, 242);">com.jkweilai.mall</font></code><font style="color:rgb(15, 17, 21);">包及其</font>**<font style="color:rgb(15, 17, 21);">所有子包</font>**<font style="color:rgb(15, 17, 21);">下的所有类（</font>**<font style="color:rgb(15, 17, 21);">没有指定类名时代表所有的类</font>**<font style="color:rgb(15, 17, 21);">）</font>
* <code>**<font style="color:rgb(15, 17, 21);background-color:rgb(235, 238, 242);">*</font>**</code><font style="color:rgb(15, 17, 21);">：所有方法</font>
* <code>**<font style="color:rgb(15, 17, 21);background-color:rgb(235, 238, 242);">(..)</font>**</code><font style="color:rgb(15, 17, 21);">：参数任意（0个或多个）</font>

<font style="color:rgb(15, 17, 21);"></font>

```java
execution(* *(..))
```

* <code>**<font style="color:rgb(15, 17, 21);background-color:rgb(235, 238, 242);">*</font>**</code><font style="color:rgb(15, 17, 21);">：返回值类型任意</font>
* <code>**<font style="color:rgb(15, 17, 21);background-color:rgb(235, 238, 242);"> </font>**</code><font style="color:rgb(15, 17, 21);">：所有类</font>
* <code>**<font style="color:rgb(15, 17, 21);background-color:rgb(235, 238, 242);">*</font>**</code><font style="color:rgb(15, 17, 21);">：所有方法</font>
* <code>**<font style="color:rgb(15, 17, 21);background-color:rgb(235, 238, 242);">(..)</font>**</code><font style="color:rgb(15, 17, 21);">：参数任意（0个或多个）</font>

## 4.使用Spring的AOP

Spring对AOP的实现包括以下3种方式：

* **<font style="color:#E8323C;">第一种方式：Spring框架结合AspectJ框架实现的AOP，基于注解方式。（只需要掌握这种）</font>**
* 第二种方式：Spring框架结合AspectJ框架实现的AOP，基于XML方式。
* 第三种方式：Spring框架自己实现的AOP，基于XML配置方式。

什么是AspectJ？（Eclipse组织的一个支持AOP的框架。AspectJ框架是独立于Spring框架之外的一个框架，Spring框架用了AspectJ）

AspectJ项目起源于帕洛阿尔托（Palo Alto）研究中心（缩写为PARC）。该中心由Xerox集团资助，Gregor Kiczales领导，从1997年开始致力于AspectJ的开发，1998年第一次发布给外部用户，2001年发布1.0 release。为了推动AspectJ技术和社团的发展，PARC在2003年3月正式将AspectJ项目移交给了Eclipse组织，因为AspectJ的发展和受关注程度大大超出了PARC的预期，他们已经无力继续维持它的发展。

### 4.1准备工作

使用Spring+AspectJ的AOP需要引入的依赖如下：

```xml
<dependency>
    <groupId>org.springframework</groupId>
    <artifactId>spring-context</artifactId>
    <version>6.2.13</version>
</dependency>
<!--spring aspects-->
<dependency>
    <groupId>org.springframework</groupId>
    <artifactId>spring-aspects</artifactId>
    <version>6.2.13</version>
</dependency>
```

Spring配置文件中添加context命名空间和aop命名空间

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
       xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
       xmlns:context="http://www.springframework.org/schema/context"
       xmlns:aop="http://www.springframework.org/schema/aop"
       xsi:schemaLocation="http://www.springframework.org/schema/beans http://www.springframework.org/schema/beans/spring-beans.xsd
                           http://www.springframework.org/schema/context http://www.springframework.org/schema/context/spring-context.xsd
                           http://www.springframework.org/schema/aop http://www.springframework.org/schema/aop/spring-aop.xsd">

</beans>
```

### 4.2基于AspectJ的AOP注解式开发

\*\*第一步：\*\*定义目标类以及目标方法

```java
package com.jkweilai.spring.service;

// 目标类
public class OrderService {
    // 目标方法
    public void generate(){
        System.out.println("订单已生成！");
    }
}
```

\*\*第二步：\*\*定义切面类

```java
package com.jkweilai.spring.service;

import org.aspectj.lang.annotation.Aspect;

// 切面类
@Aspect
public class MyAspect {
}
```

\*\*第三步：\*\*目标类和切面类都纳入spring bean管理

在目标类OrderService上添加\*\*<font style="color:#E8323C;">@Component</font>\*\*注解。

在切面类MyAspect类上添加\*\*<font style="color:#E8323C;">@Component</font>\*\*注解。

\*\*第四步：\*\*在spring配置文件中添加组建扫描

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
       xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
       xmlns:context="http://www.springframework.org/schema/context"
       xmlns:aop="http://www.springframework.org/schema/aop"
       xsi:schemaLocation="http://www.springframework.org/schema/beans http://www.springframework.org/schema/beans/spring-beans.xsd
                           http://www.springframework.org/schema/context http://www.springframework.org/schema/context/spring-context.xsd
                           http://www.springframework.org/schema/aop http://www.springframework.org/schema/aop/spring-aop.xsd">
    <!--开启组件扫描-->
    <context:component-scan base-package="com.jkweilai.spring.service"/>
</beans>
```

\*\*第五步：\*\*在切面类中添加通知

```java
package com.jkweilai.spring.service;

import org.springframework.stereotype.Component;
import org.aspectj.lang.annotation.Aspect;

// 切面类
@Aspect
@Component
public class MyAspect {
    // 这就是需要增强的代码（通知）
    public void advice(){
        System.out.println("我是一个通知");
    }
}

```

\*\*第六步：\*\*在通知上添加切点表达式

```java
package com.jkweilai.spring.service;

import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import org.aspectj.lang.annotation.Aspect;

// 切面类
@Aspect
@Component
public class MyAspect {
    
    // 切点表达式
    @Before("execution(* com.jkweilai.spring.service.OrderService.*(..))")
    // 这就是需要增强的代码（通知）
    public void advice(){
        System.out.println("我是一个通知");
    }
}
```

**<font style="color:#E8323C;">注解@Before表示前置通知。</font>**

\*\*第七步：\*\*在spring配置文件中启用自动代理

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
       xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
       xmlns:context="http://www.springframework.org/schema/context"
       xmlns:aop="http://www.springframework.org/schema/aop"
       xsi:schemaLocation="http://www.springframework.org/schema/beans http://www.springframework.org/schema/beans/spring-beans.xsd
                           http://www.springframework.org/schema/context http://www.springframework.org/schema/context/spring-context.xsd
                           http://www.springframework.org/schema/aop http://www.springframework.org/schema/aop/spring-aop.xsd">
    <!--开启组件扫描-->
    <context:component-scan base-package="com.jkweilai.spring.service"/>
    <!--开启自动代理-->
    <aop:aspectj-autoproxy proxy-target-class="true"/>
</beans>
```

<code>**<font style="color:#E8323C;"><aop:aspectj-autoproxy proxy-target-class="true"/></font>**</code>**<font style="color:#E8323C;"> 开启自动代理之后，凡是带有@Aspect注解的bean都会生成代理对象。</font>**

<code>**<font style="color:#E8323C;">proxy-target-class="true"</font>**</code>**<font style="color:#E8323C;"> 表示采用cglib动态代理。</font>**

<code>**<font style="color:#E8323C;">proxy-target-class="false"</font>**</code>**<font style="color:#E8323C;"> 表示采用jdk动态代理。默认值是false。即使写成false，当没有接口的时候，也会自动选择cglib生成代理类。</font>**

测试程序：

```java
package com.jkweilai.spring.test;

import com.jkweilai.spring.service.OrderService;
import org.junit.Test;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class AOPTest {
    @Test
    public void testAOP(){
        ApplicationContext applicationContext = new ClassPathXmlApplicationContext("spring-aspectj-aop-annotation.xml");
        OrderService orderService = applicationContext.getBean("orderService", OrderService.class);
        orderService.generate();
    }
}

```

运行结果：

![1665843923087-e1116f09-2470-46cb-b21a-1526f62cab50.png](./note12-面向切面编程AOP.assets/1665843923087-e1116f09-2470-46cb-b21a-1526f62cab50-978444.png)

### 4.3全注解式开发AOP

就是编写一个类，在这个类上面使用大量注解来代替spring的配置文件，spring配置文件消失了，如下：

```java
package com.jkweilai.spring.service;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@Configuration
@ComponentScan("com.jkweilai.spring.service")
@EnableAspectJAutoProxy(proxyTargetClass = true)
public class SpringConfiguration {
}
```

测试程序也变化了：

```java
@Test
public void testAOPWithAllAnnotation(){
    ApplicationContext applicationContext = new AnnotationConfigApplicationContext(SpringConfiguration.class);
    OrderService orderService = applicationContext.getBean("orderService", OrderService.class);
    orderService.generate();
}
```

### 4.4通知类型

通知类型包括：

* **<font style="color:rgb(15, 17, 21);">前置通知：@Before</font>**<font style="color:rgb(15, 17, 21);"> 目标方法执行之前的通知</font>
* **<font style="color:rgb(15, 17, 21);">后置通知：@After</font>**<font style="color:rgb(15, 17, 21);"> 目标方法不管是否成功结束，后置通知都会执行（即使有未捕获的异常）</font>
* **<font style="color:rgb(15, 17, 21);">返回通知：@AfterReturning</font>**<font style="color:rgb(15, 17, 21);"> 目标方法成功执行返回后执行的通知（目标方法出现未捕获的异常时，不会执行）</font>
* **<font style="color:rgb(15, 17, 21);">异常通知：@AfterThrowing</font>**<font style="color:rgb(15, 17, 21);"> 目标方法发生异常后执行的通知</font>
* **<font style="color:rgb(15, 17, 21);">环绕通知：@Around</font>**<font style="color:rgb(15, 17, 21);"> 目标方法执行之前和之后都可添加通知，</font>**<font style="color:rgb(15, 17, 21);">可以控制目标方法是否执行</font>**

**执行顺序：**

* **<font style="color:rgb(15, 17, 21);">正常执行：</font>**<font style="color:rgb(15, 17, 21);">@Around前半 → @Before → 目标方法 → @AfterReturning → @After → @Around后半</font>
* **<font style="color:rgb(15, 17, 21);">异常执行：</font>**<font style="color:rgb(15, 17, 21);">@Around前半 → @Before → 目标方法 → @AfterThrowing → @After → @Around后半</font>
* **<font style="color:rgb(15, 17, 21);">注意：</font>**<font style="color:rgb(15, 17, 21);">目标方法出现异常，并且最终异常没有捕获的话，@Around后半  不会执行。</font>

接下来，编写程序来测试这几个通知的执行顺序：

```java
package com.jkweilai.spring.service;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

// 切面类
@Component
@Aspect
public class MyAspect {

    @Around("execution(* com.jkweilai.spring.service.OrderService.*(..))")
    public Object aroundAdvice(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
        System.out.println("环绕通知开始");
        // 执行目标方法。
        Object retValue = proceedingJoinPoint.proceed();
        System.out.println("环绕通知结束");
        return retValue;
    }

    @Before("execution(* com.jkweilai.spring.service.OrderService.*(..))")
    public void beforeAdvice(){
        System.out.println("前置通知");
    }

    @AfterReturning("execution(* com.jkweilai.spring.service.OrderService.*(..))")
    public void afterReturningAdvice(){
        System.out.println("返回通知");
    }

    @AfterThrowing("execution(* com.jkweilai.spring.service.OrderService.*(..))")
    public void afterThrowingAdvice(){
        System.out.println("异常通知");
    }

    @After("execution(* com.jkweilai.spring.service.OrderService.*(..))")
    public void afterAdvice(){
        System.out.println("后置通知");
    }

}
```

```java
package com.jkweilai.spring.service;

import org.springframework.stereotype.Component;

// 目标类
@Component
public class OrderService {
    // 目标方法
    public void generate(){
        System.out.println("订单已生成！");
    }
}

```

```java
package com.jkweilai.spring.test;

import com.jkweilai.spring.service.OrderService;
import org.junit.Test;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class AOPTest {
    @Test
    public void testAOP(){
        ApplicationContext applicationContext = new ClassPathXmlApplicationContext("spring-aspectj-aop-annotation.xml");
        OrderService orderService = applicationContext.getBean("orderService", OrderService.class);
        orderService.generate();
    }
}
```

执行结果：

![1727354763970-e62d8306-982e-4d23-881d-802a4213f2d3.png](./note12-面向切面编程AOP.assets/1727354763970-e62d8306-982e-4d23-881d-802a4213f2d3-401273.png)

通过上面的执行结果就可以判断他们的执行顺序了，这里不再赘述。

结果中没有异常通知，这是因为目标程序执行过程中没有发生异常。我们尝试让目标方法发生异常：

```java
package com.jkweilai.spring.service;

import org.springframework.stereotype.Component;

// 目标类
@Component
public class OrderService {
    // 目标方法
    public void generate(){
        System.out.println("订单已生成！");
        if (1 == 1) {
            throw new RuntimeException("模拟异常发生");
        }
    }
}
```

再次执行测试程序，结果如下：

![1727354892988-43f912b5-9d3d-4ae4-b5ee-640a69d7359c.png](./note12-面向切面编程AOP.assets/1727354892988-43f912b5-9d3d-4ae4-b5ee-640a69d7359c-554947.png)

通过测试得知，当发生异常之后，后置通知也会执行。

出现异常之后，如果**未捕获该异常**，\*\*<font style="color:#E8323C;">返回通知</font>**和**<font style="color:#E8323C;">环绕通知的结束部分</font>\*\*不会执行。

出现异常之后，如果**捕获了该异常**，\*\*<font style="color:#E8323C;">返回通知</font>**不会执行，但**<font style="color:#DF2A3F;">环绕通知的结束部分</font>\*\*会执行。（可以自行测试一下）

### 4.5切面的先后顺序

我们知道，业务流程当中不一定只有一个切面，可能有的切面控制事务，有的记录日志，有的进行安全控制，如果多个切面的话，顺序如何控制：**<font style="color:#E8323C;">可以使用@Order注解来标识切面类，为@Order注解的value指定一个整数型的数字，数字越小，优先级越高</font>**。

再定义一个切面类，如下：

```java
package com.jkweilai.spring.service;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Order(1) //设置优先级
public class YourAspect {

    @Around("execution(* com.jkweilai.spring.service.OrderService.*(..))")
    public Object aroundAdvice(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
        System.out.println("YourAspect环绕通知开始");
        // 执行目标方法。
        Object retValue = proceedingJoinPoint.proceed();
        System.out.println("YourAspect环绕通知结束");
        return retValue;
    }

    @Before("execution(* com.jkweilai.spring.service.OrderService.*(..))")
    public void beforeAdvice(){
        System.out.println("YourAspect前置通知");
    }

    @AfterReturning("execution(* com.jkweilai.spring.service.OrderService.*(..))")
    public void afterReturningAdvice(){
        System.out.println("YourAspect返回通知");
    }

    @AfterThrowing("execution(* com.jkweilai.spring.service.OrderService.*(..))")
    public void afterThrowingAdvice(){
        System.out.println("YourAspect异常通知");
    }

    @After("execution(* com.jkweilai.spring.service.OrderService.*(..))")
    public void afterAdvice(){
        System.out.println("YourAspect后置通知");
    }
}

```

```java
package com.jkweilai.spring.service;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

// 切面类
@Component
@Aspect
@Order(2) //设置优先级
public class MyAspect {

    @Around("execution(* com.jkweilai.spring.service.OrderService.*(..))")
    public Object aroundAdvice(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
        System.out.println("环绕通知开始");
        // 执行目标方法。
        Object retValue = proceedingJoinPoint.proceed();
        System.out.println("环绕通知结束");
        return retValue;
    }

    @Before("execution(* com.jkweilai.spring.service.OrderService.*(..))")
    public void beforeAdvice(){
        System.out.println("前置通知");
    }

    @AfterReturning("execution(* com.jkweilai.spring.service.OrderService.*(..))")
    public void afterReturningAdvice(){
        System.out.println("返回通知");
    }

    @AfterThrowing("execution(* com.jkweilai.spring.service.OrderService.*(..))")
    public void afterThrowingAdvice(){
        System.out.println("异常通知");
    }

    @After("execution(* com.jkweilai.spring.service.OrderService.*(..))")
    public void afterAdvice(){
        System.out.println("后置通知");
    }

}
```

执行测试程序：

![1727355165649-0a4443b6-5ac5-4f38-a23f-756af6585dbc.png](./note12-面向切面编程AOP.assets/1727355165649-0a4443b6-5ac5-4f38-a23f-756af6585dbc-617429.png)

通过修改@Order注解的整数值来切换顺序，执行测试程序：

![1727355225994-ecb4fbe1-2611-477b-a319-d64a5a897153.png](./note12-面向切面编程AOP.assets/1727355225994-ecb4fbe1-2611-477b-a319-d64a5a897153-626228.png)

### 4.6优化使用切点表达式

观看以下代码中的切点表达式：

```java
package com.jkweilai.spring.service;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

// 切面类
@Component
@Aspect
@Order(2)
public class MyAspect {

    @Around("execution(* com.jkweilai.spring.service.OrderService.*(..))")
    public Object aroundAdvice(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
        System.out.println("环绕通知开始");
        // 执行目标方法。
        Object retValue = proceedingJoinPoint.proceed();
        System.out.println("环绕通知结束");
        return retValue;
    }

    @Before("execution(* com.jkweilai.spring.service.OrderService.*(..))")
    public void beforeAdvice(){
        System.out.println("前置通知");
    }

    @AfterReturning("execution(* com.jkweilai.spring.service.OrderService.*(..))")
    public void afterReturningAdvice(){
        System.out.println("返回通知");
    }

    @AfterThrowing("execution(* com.jkweilai.spring.service.OrderService.*(..))")
    public void afterThrowingAdvice(){
        System.out.println("异常通知");
    }

    @After("execution(* com.jkweilai.spring.service.OrderService.*(..))")
    public void afterAdvice(){
        System.out.println("后置通知");
    }

}

```

缺点是：

* 第一：切点表达式重复写了多次，没有得到复用。
* 第二：如果要修改切点表达式，需要修改多处，难维护。

可以这样做：将切点表达式单独的定义出来，在需要的位置引入即可。如下：

```java
package com.jkweilai.spring.service;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

// 切面类
@Component
@Aspect
@Order(2)
public class MyAspect {
    
    @Pointcut("execution(* com.jkweilai.spring.service.OrderService.*(..))")
    public void pointcut(){}

    @Around("pointcut()")
    public Object aroundAdvice(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
        System.out.println("环绕通知开始");
        // 执行目标方法。
        Object retValue = proceedingJoinPoint.proceed();
        System.out.println("环绕通知结束");
        return retValue;
    }

    @Before("pointcut()")
    public void beforeAdvice(){
        System.out.println("前置通知");
    }

    @AfterReturning("pointcut()")
    public void afterReturningAdvice(){
        System.out.println("返回通知");
    }

    @AfterThrowing("pointcut()")
    public void afterThrowingAdvice(){
        System.out.println("异常通知");
    }

    @After("pointcut()")
    public void afterAdvice(){
        System.out.println("后置通知");
    }

}

```

使用@Pointcut注解来定义独立的切点表达式。

注意这个@Pointcut注解标注的方法随意，只是起到一个能够让@Pointcut注解编写的位置。

## 5.AOP的实际案例：事务处理

项目中的事务控制是在所难免的。在一个业务流程当中，可能需要多条DML语句共同完成，为了保证数据的安全，这多条DML语句要么同时成功，要么同时失败。这就需要添加事务控制的代码。例如以下伪代码：

```java
class 业务类1{
    public void 业务方法1(){
        try{
            // 开启事务
            startTransaction();
            
            // 执行核心业务逻辑
            step1();
            step2();
            step3();
            ....
            
            // 提交事务
            commitTransaction();
        }catch(Exception e){
            // 回滚事务
            rollbackTransaction();
        }
    }
    public void 业务方法2(){
        try{
            // 开启事务
            startTransaction();
            
            // 执行核心业务逻辑
            step1();
            step2();
            step3();
            ....
            
            // 提交事务
            commitTransaction();
        }catch(Exception e){
            // 回滚事务
            rollbackTransaction();
        }
    }
    public void 业务方法3(){
        try{
            // 开启事务
            startTransaction();
            
            // 执行核心业务逻辑
            step1();
            step2();
            step3();
            ....
            
            // 提交事务
            commitTransaction();
        }catch(Exception e){
            // 回滚事务
            rollbackTransaction();
        }
    }
}

class 业务类2{
    public void 业务方法1(){
        try{
            // 开启事务
            startTransaction();
            
            // 执行核心业务逻辑
            step1();
            step2();
            step3();
            ....
            
            // 提交事务
            commitTransaction();
        }catch(Exception e){
            // 回滚事务
            rollbackTransaction();
        }
    }
    public void 业务方法2(){
        try{
            // 开启事务
            startTransaction();
            
            // 执行核心业务逻辑
            step1();
            step2();
            step3();
            ....
            
            // 提交事务
            commitTransaction();
        }catch(Exception e){
            // 回滚事务
            rollbackTransaction();
        }
    }
    public void 业务方法3(){
        try{
            // 开启事务
            startTransaction();
            
            // 执行核心业务逻辑
            step1();
            step2();
            step3();
            ....
            
            // 提交事务
            commitTransaction();
        }catch(Exception e){
            // 回滚事务
            rollbackTransaction();
        }
    }
}
//......
```

可以看到，这些业务类中的每一个业务方法都是需要控制事务的，而控制事务的代码又是固定的格式，都是：

```java
try{
    // 开启事务
    startTransaction();

    // 执行核心业务逻辑
    //......

    // 提交事务
    commitTransaction();
}catch(Exception e){
    // 回滚事务
    rollbackTransaction();
}
```

这个控制事务的代码就是和业务逻辑没有关系的“**<font style="color:#E8323C;">交叉业务</font>**”。以上伪代码当中可以看到这些交叉业务的代码没有得到复用，并且如果这些交叉业务代码需要修改，那必然需要修改多处，难维护，怎么解决？可以采用AOP思想解决。可以把以上控制事务的代码作为环绕通知，切入到目标类的方法当中。接下来我们做一下这件事，有两个业务类，如下：

```java
package com.jkweilai.spring.biz;

import org.springframework.stereotype.Component;

@Component
// 业务类
public class AccountService {
    // 转账业务方法
    public void transfer(){
        System.out.println("正在进行银行账户转账");
    }
    // 取款业务方法
    public void withdraw(){
        System.out.println("正在进行取款操作");
    }
}

```

```java
package com.jkweilai.spring.biz;

import org.springframework.stereotype.Component;

@Component
// 业务类
public class OrderService {
    // 生成订单
    public void generate(){
        System.out.println("正在生成订单");
    }
    // 取消订单
    public void cancel(){
        System.out.println("正在取消订单");
    }
}
```

注意，以上两个业务类已经纳入spring bean的管理，因为都添加了@Component注解。

接下来我们给以上两个业务类的4个方法添加事务控制代码，使用AOP来完成：

```java
package com.jkweilai.spring.biz;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
// 事务切面类
public class TransactionAspect {
    
    @Around("execution(* com.jkweilai.spring.biz..*(..))")
    public Object aroundAdvice(ProceedingJoinPoint proceedingJoinPoint){
        Object retValue = null;
        try {
            System.out.println("开启事务");
            // 执行目标
            retValue = proceedingJoinPoint.proceed();
            System.out.println("提交事务");
        } catch (Throwable e) {
            System.out.println("回滚事务");
        }
        return retValue;
    }
}

```

你看，这个事务控制代码是不是只需要写一次就行了，并且修改起来也没有成本。编写测试程序：

```java
package com.jkweilai.spring.test;

import com.jkweilai.spring.biz.AccountService;
import com.jkweilai.spring.biz.OrderService;
import com.jkweilai.spring.service.SpringConfiguration;
import org.junit.Test;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class AOPTest2 {
    @Test
    public void testTransaction(){
        ApplicationContext applicationContext = new AnnotationConfigApplicationContext(SpringConfiguration.class);
        OrderService orderService = applicationContext.getBean("orderService", OrderService.class);
        AccountService accountService = applicationContext.getBean("accountService", AccountService.class);
        // 生成订单
        orderService.generate();
        // 取消订单
        orderService.cancel();
        // 转账
        accountService.transfer();
        // 取款
        accountService.withdraw();
    }
}
```

执行结果：

![1763900978755-59d9c5ec-850c-40b3-8d90-98163a7d2429.png](./note12-面向切面编程AOP.assets/1763900978755-59d9c5ec-850c-40b3-8d90-98163a7d2429-709389.png)

通过测试可以看到，所有的业务方法都添加了事务控制的代码。

## 6.AOP的实际案例：安全日志

需求是这样的：项目开发结束了，已经上线了。运行正常。客户提出了新的需求：凡是在系统中进行修改操作的，删除操作的，新增操作的，都要把这个人记录下来。因为这几个操作是属于危险行为。例如有业务类和业务方法：

```java
package com.jkweilai.spring.biz;

import org.springframework.stereotype.Component;

@Component
//用户业务
public class UserService {
    public void getUser(){
        System.out.println("获取用户信息");
    }
    public void saveUser(){
        System.out.println("保存用户");
    }
    public void deleteUser(){
        System.out.println("删除用户");
    }
    public void modifyUser(){
        System.out.println("修改用户");
    }
}
```

```java
package com.jkweilai.spring.biz;

import org.springframework.stereotype.Component;

// 商品业务类
@Component
public class ProductService {
    public void getProduct(){
        System.out.println("获取商品信息");
    }
    public void saveProduct(){
        System.out.println("保存商品");
    }
    public void deleteProduct(){
        System.out.println("删除商品");
    }
    public void modifyProduct(){
        System.out.println("修改商品");
    }
}


```

注意：已经添加了@Component注解。

接下来我们使用aop来解决上面的需求：编写一个负责安全的切面类

```java
package com.jkweilai.spring.biz;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

@Component
@Aspect
public class SecurityAspect {

    @Pointcut("execution(* com.jkweilai.spring.biz..save*(..))")
    public void savePointcut(){}

    @Pointcut("execution(* com.jkweilai.spring.biz..delete*(..))")
    public void deletePointcut(){}

    @Pointcut("execution(* com.jkweilai.spring.biz..modify*(..))")
    public void modifyPointcut(){}

    @Before("savePointcut() || deletePointcut() || modifyPointcut()")
    public void beforeAdivce(JoinPoint joinpoint){
        System.out.println("XXX操作员正在操作"+joinpoint.getSignature().getName()+"方法");
    }
}

```

```java
@Test
public void testSecurity(){
    ApplicationContext applicationContext = new AnnotationConfigApplicationContext(SpringConfiguration.class);
    UserService userService = applicationContext.getBean("userService", UserService.class);
    ProductService productService = applicationContext.getBean("productService", ProductService.class);
    userService.getUser();
    userService.saveUser();
    userService.deleteUser();
    userService.modifyUser();
    productService.getProduct();
    productService.saveProduct();
    productService.deleteProduct();
    productService.modifyProduct();
}
```

执行结果：

![1763901002972-6212a72e-2316-44ba-80a2-9c2817a277df.png](./note12-面向切面编程AOP.assets/1763901002972-6212a72e-2316-44ba-80a2-9c2817a277df-206401.png)

# 扩展：使用AspectJ进行面向切面编程（AOP）

[使用AspectJ进行面向切面编程（AOP） - 知乎](https://zhuanlan.zhihu.com/p/685271784)



# 演练1：使用spring+aspectJ进行aop开发

## 1.1新建一个模块起名spring-008-aop-aspectj，然后引入相关的依赖

![image-20261130184202888](./note12-面向切面编程AOP.assets/image-20261130184202888.png)

## 1.2在src/main/resources/文件夹里面新建一个配置文件起名spring-aop-aspectj.xml,需要导入context命名空间和aop命名空间

![image-20261130184818427](./note12-面向切面编程AOP.assets/image-20261130184818427.png)

## 1.3新建一个包org.kenny.springaop.service,在里面新建一个OrderService类

![image-20261130185451477](./note12-面向切面编程AOP.assets/image-20261130185451477.png)

## 1.4定义一个切面类，在org.kenny.springaop.aspect包里面定义一个类在他的上面添加一个@Aspect注解即可

![image-20261130190815033](./note12-面向切面编程AOP.assets/image-20261130190815033.png)

## 1.5把OrderService类纳入IoC容器，也就是在他的上面添加@Service注解

![image-20261130191056382](./note12-面向切面编程AOP.assets/image-20261130191056382.png)

## 1.6给切面类添加一个@Component注解，因为他也是一个bean

![image-20261130191412416](./note12-面向切面编程AOP.assets/image-20261130191412416.png)

## 1.7在spring-aop-aspectj.xml配置文件在开启包扫描，包为了编程方便我们把springaop包改名spring，我们扫描org.kenny.spring

![image-20261130200038159](./note12-面向切面编程AOP.assets/image-20261130200038159.png)

## 1.8在切面类里面添加通知，其实就是一个函数，然后在他的上面添加一个注解，在注解里面写切点表达式指定哪些类的哪些方法可以应用切片代理

![image-20261130195235293](./note12-面向切面编程AOP.assets/image-20261130195235293.png)

## 1.9回调spring-aop-aspectj.xml中，开启自动道理功能。默认是使用jdk动态代理我们把proxy-target-class设置为true表示使用CGLiB动态代理

![image-20261130192726430](./note12-面向切面编程AOP.assets/image-20261130192726430.png)

## 1.10测试一下，顺利通过

![image-20261130195352271](./note12-面向切面编程AOP.assets/image-20261130195352271.png)

## 1.11这个通知方法也可以添加切入点参数

![image-20261130195613617](./note12-面向切面编程AOP.assets/image-20261130195613617.png)

# 演练2：使用spring+aspectJ进行aop全注解开发

## 2.1还是上面的项目，我们新建一个config子包，在里面新建一个SpringConfig类然后给它添加一个Configuration注解，然后需要添加组件扫描功能，指定需要扫描的包，还要提交一个EnableAspectJAutoProxy注解开启自动代理

![image-20261130204015309](./note12-面向切面编程AOP.assets/image-20261130204015309.png)

## 2.2 运行下面的测试代码，顺利通过

![image-20261130204104087](./note12-面向切面编程AOP.assets/image-20261130204104087.png)

## 建议以后都使用全注解开发

## 注意，在获取bean的时候，其实可以把前面的名字去掉

![image-20261130204944829](./note12-面向切面编程AOP.assets/image-20261130204944829.png)

# 演练3.通知类型测试

## 3.1还是上面的项目,我们把剩余的通知方法都写上，一共有5个通知方法，注意有一个@Around注解的环绕通知非常重要，而且很特别，如果这个调整方法没有处理好，程序是无法执行目标方法的。而且我们需要它来获取目标方法的执行结果，他的代码是这么写的，参数也比较特别，是ProceedingJoinPoint类型而不是JoinPoint类型，这个需要注意

![image-20261130213316357](./note12-面向切面编程AOP.assets/image-20261130213316357.png)

## 3.2 运行测试代码，效果如下

![image-20261130213506530](./note12-面向切面编程AOP.assets/image-20261130213506530.png)

### 注意：返回后通知或者说是返回通知，是在后者通知之前执行的。因为它的执行时机是在刚刚执行完成目标方法的return语句的时候触发，而后置通知是在方法执行完成后在花括号的外面的时候触发

## 3.3我们可以在环绕通知方法里面用随机的方式来控制目标方法执行或者不执行，比如我们现在修改一下代码

![image-20261130214932175](./note12-面向切面编程AOP.assets/image-20261130214932175.png)

## 3.4 测试一下

![image-20261130215004893](./note12-面向切面编程AOP.assets/image-20261130215004893.png)

![image-20261130215033661](./note12-面向切面编程AOP.assets/image-20261130215033661.png)

![image-20261130215105135](./note12-面向切面编程AOP.assets/image-20261130215105135.png)

### 注意：从这里我们也可以看出，前置通知和后置通知以及返回通知的执行前提是目标方法执行了，而环绕通知总是会执行

## 3.5继续测试，我们把环绕通知的代码再修改一下

![image-20261130215636539](./note12-面向切面编程AOP.assets/image-20261130215636539.png)

## 3.6我们给目标类添加一个目标方法

![image-20261130215820602](./note12-面向切面编程AOP.assets/image-20261130215820602.png)

## 3.7此时运行目标对象的方法，的可以拿到只的，

![image-20261130220256704](./note12-面向切面编程AOP.assets/image-20261130220256704.png)

## 3.8 假如我们在环绕方法里面把返回值改为null

![image-20261130220344684](./note12-面向切面编程AOP.assets/image-20261130220344684.png)

## 3.9再次运行genNumber方法就获取不到值

![image-20261130220431904](./note12-面向切面编程AOP.assets/image-20261130220431904.png)

## 3.10.然后我们把它改回来

![image-20261130220521433](./note12-面向切面编程AOP.assets/image-20261130220521433.png)

## 3.11.此时又能够拿到值了

![image-20261130220558971](./note12-面向切面编程AOP.assets/image-20261130220558971.png)

## 3.12然后我们来参数一下有异常时的执行顺序，我们故意在目标方法里面引发一个异常

![image-20261201113329510](./note12-面向切面编程AOP.assets/image-20261201113329510.png)

## 3.13运行测试代码，效果如下

![image-20261201113633315](./note12-面向切面编程AOP.assets/image-20261201113633315.png)

## 3.14.我们发现运行顺序是 环绕通知的前半部分->前置通知->目标方法(引发了异常)-》异常通知-》后置通知,环绕通知的后半部分没有执行，此外出现异常通知的时候，是不会出现返回通知的。因为程序是不正常结束，return语句没有执行。后置通知是只要你调用了目标方法，不管是否出异常，它都会执行，这个通知也是比较特殊的。还有一点需要注意，如果你的程序是抛异常的，环绕通知的后半部分不会执行，但是如果你的程序是处理异常而且不会把异常往外抛，环绕通知的后半部分会执行。我们来修改一下代码

![image-20261201115509986](./note12-面向切面编程AOP.assets/image-20261201115509986.png)

## 3.15.效果如下

![image-20261201115604137](./note12-面向切面编程AOP.assets/image-20261201115604137.png)

## 3.16注意：在实际开发中，我们更倾向于把异常抛出，而不是吞没，所以一般我们都需要环绕通知的后半部分不要执行。我们还是把代码改回来

![image-20261201120211109](./note12-面向切面编程AOP.assets/image-20261201120211109.png)

## 3.17在控制事务的时候，发生了异常我们是需要处理的，因为事务需要回滚，但是处理后，我们还是需要把他往上抛。因为如果只是一个web项目，我们需要前端知道后端出异常了。

# 演练4.切点表达式优化

## 1.上面的案例中，我们在多个地方使用了同一个切点表达式，但是我们并没有使用代码复用，而且如果需要修改表达式，我们需要修改多个地方，现在我们就会优化一下，我们可以在切片类里面写一个叫做pointcut的空方法，不要有任何代码，然后在他的上面添加切点表达式使用@Pointcut注解

![image-20261201124852663](./note12-面向切面编程AOP.assets/image-20261201124852663.png)

## 2.然后在所有需要切点表达式的地方调用这个函数即可，注意注意在""里面调用

![image-20261201125113214](./note12-面向切面编程AOP.assets/image-20261201125113214.png)

## 3.然后把目标类的引发异常的代码注释了

![image-20261201125202267](./note12-面向切面编程AOP.assets/image-20261201125202267.png)

## 4.发现代码也是可以正常执行的

![image-20261201125245249](./note12-面向切面编程AOP.assets/image-20261201125245249.png)

# 演练5.AOP的实际案例：事务处理

## 1.新建一个模块，起名：spring-009-aop-aspectj-tx,添加相关依赖

![image-20261201130239520](./note12-面向切面编程AOP.assets/image-20261201130239520.png)

## 2.新建一个org.kenny.spring.aop.service包，在里面创建2个接口UserService和OrderService，然后创建一个impl子包，里面创建一个OrderServiceImpl实现类，实现OrderService接口，创建一个UserServiceImpl实现类，实现UserService接口

![image-20261201131522676](./note12-面向切面编程AOP.assets/image-20261201131522676.png)

![image-20261201131600792](./note12-面向切面编程AOP.assets/image-20261201131600792.png)

## 3.在org.kenny.spring.aop包里面新建一个config子包，在里面创建一个SpringConfig类，需要添加@Configuration注解和@ComponentScan注解和一个@EnableAspectJAutoProxy注解

![image-20261201132345742](./note12-面向切面编程AOP.assets/image-20261201132345742.png)

## 4.在org.kenny.spring.aop里面新建一个aspect子包，在里面新建一个TransactionAspect类，注意，这里的写法有点技巧

![image-20261201134544226](./note12-面向切面编程AOP.assets/image-20261201134544226.png)

## 5.为了更加规范，我们修改了这两个接口的方法名称一个saveOrder,另外一个saveUser，然后新建一个测试类，添加一个测试方法

![image-20261201135405506](./note12-面向切面编程AOP.assets/image-20261201135405506.png)

### 代码是可以正常运行的，而且添加了事务功能

![image-20261201135711916](./note12-面向切面编程AOP.assets/image-20261201135711916.png)

## 6.如果此时我们给OrderService添加一个test方法

![image-20261201135958257](./note12-面向切面编程AOP.assets/image-20261201135958257.png)

## 7.调用这个方法，是没有事务功能的

![image-20261201140149852](./note12-面向切面编程AOP.assets/image-20261201140149852.png)

# 演练6.AOP的实际案例：安全日志

## 6.1.创建一个模块，spring-010-aop-aspectj-logging,然后添加相关依赖

![image-20261201141726039](./note12-面向切面编程AOP.assets/image-20261201141726039.png)

## 6.2然后在main/resources文件夹里面新建一个logback.xml

![image-20261201142004583](./note12-面向切面编程AOP.assets/image-20261201142004583.png)

## 6.3.新建一个包org.kenny.spring.config,在里面新建一个SpringConfig类，然后新建一个包org.kenny.spring.service,在里面新建一个UserService类和一个ProductService类，方法名称需要有点规律的。不要太随便因为是要匹配切点表达式的。

![image-20261201143122872](./note12-面向切面编程AOP.assets/image-20261201143122872.png)

![image-20261201142840152](./note12-面向切面编程AOP.assets/image-20261201142840152.png)

![image-20261201142824175](./note12-面向切面编程AOP.assets/image-20261201142824175.png)

## 6.4新建一个aspect子包，在里面新建一个SecureLogAspect类

![image-20261201153532090](./note12-面向切面编程AOP.assets/image-20261201153532090.png)

## 6.5然后我们添加一个测试方法，效果如下

![image-20261201153643460](./note12-面向切面编程AOP.assets/image-20261201153643460.png)

![image-20261201153752331](./note12-面向切面编程AOP.assets/image-20261201153752331.png)