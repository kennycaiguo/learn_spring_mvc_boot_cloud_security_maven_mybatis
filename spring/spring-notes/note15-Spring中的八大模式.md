# Spring中的八大模式

## 简单工厂模式

获取 bean 的时候可以通过简单工厂模式（静态工厂模式）来获取；

## 工厂方法模式

FactoryBean是典型的工厂方法模式。在配置文件中通过factory-method属性来指定工厂方法，该方法是一个实例方法。

## 单例模式

Spring用的是双重判断加锁的单例模式。请看下面代码，我们之前讲解Bean的循环依赖的时候见过：

![1666663352271-4ba8d737-1e32-4f0e-b01a-aa305ad3abea.png](./note15-Spring中的八大模式.assets/1666663352271-4ba8d737-1e32-4f0e-b01a-aa305ad3abea-514217.png)

## 代理模式

Spring的AOP就是使用了动态代理实现的。

## 装饰器模式

JavaSE中的IO流是非常典型的装饰器模式。

**IoC 容器中的 Bean 包装：**

```java
// Bean 的装饰器模式应用
BeanWrapper wrapper = new BeanWrapperImpl(targetObject);
```

<font style="color:rgb(15, 17, 21);">Spring 使用装饰器来增强 Bean 的功能，如属性访问、类型转换等。</font>

<font style="color:rgb(15, 17, 21);"></font>

**<font style="color:#F5222D;">Spring中类名中带有：Decorator和Wrapper单词的类，都是装饰器模式。</font>**

**<font style="color:#F5222D;"></font>**

### 注意：装饰器模式和代理模式的区别

![image-20261203111054653](./note15-Spring中的八大模式.assets/image-20261203111054653.png)

## 观察者模式

### 什么是观察者模式

**<font style="color:rgb(15, 17, 21);">观察者模式（Observer Pattern）</font>**<font style="color:rgb(15, 17, 21);"> 定义了一种 </font>**<font style="color:rgb(15, 17, 21);">一对多</font>**<font style="color:rgb(15, 17, 21);"> 的依赖关系：当一个 </font>**<font style="color:rgb(15, 17, 21);">被观察者</font>**<font style="color:rgb(15, 17, 21);"> 的状态发生变化时，所有 </font>**<font style="color:rgb(15, 17, 21);">观察者</font>**<font style="color:rgb(15, 17, 21);"> 都会收到通知并自动更新。</font>

<font style="color:rgb(15, 17, 21);">通俗理解：</font>**<font style="color:rgb(15, 17, 21);">"你订阅了我（被观察者）的动态，我一发消息，所有订阅的人（观察者）都能收到。"</font>**

**<font style="color:rgb(15, 17, 21);">观察者模式就是让被观察者持有所有观察者的引用，状态变化时遍历列表调用每个观察者的更新方法，实现"一对多"的自动通知。</font>**

**<font style="color:rgb(15, 17, 21);">代码示例：</font>**

```java
import java.util.ArrayList;
import java.util.List;

// 被观察者：状态变化时会通知所有观察者
class Subject {
    private List<Runnable> observers = new ArrayList<>();  // 观察者列表
    
    public void addObserver(Runnable observer) {  // 注册观察者
        observers.add(observer); 
    }
    
    public void notifyObservers() {  // 通知所有观察者
        observers.forEach(Runnable::run); 
    }
}

// 使用
public class Main {
    public static void main(String[] args) {
        Subject subject = new Subject();  // 被观察者
        
        // 观察者1：用 Lambda 表达式实现 Runnable
        subject.addObserver(() -> System.out.println("观察者1收到通知"));
        
        // 观察者2：用 Lambda 表达式实现 Runnable
        subject.addObserver(() -> System.out.println("观察者2收到通知"));

        // 这里可能是 被观察者 的状态发生变化了...
        // 当被观察者发生状态变化时，通过这个方法来通知所有的观察者。
        subject.notifyObservers();
    }
}
```

### Spring 容器生命周期管理

在 `AbstractApplicationContext` 的 `refresh()` 方法中：

```java
public abstract class AbstractApplicationContext {
    
    private ApplicationEventMulticaster applicationEventMulticaster;  // 事件广播器（被观察者）
    private Set<ApplicationListener<?>> applicationListeners;        // 所有监听器（观察者）
    
    // Spring 容器启动的核心方法
    public void refresh() {
        // 1. 创建事件广播器
        initApplicationEventMulticaster();
        
        // 2. 把观察者注册到广播器
        registerListeners(); 
        
        // 3. 创建所有单例 Bean
        finishBeanFactoryInitialization();
        
        // 4. 容器启动完成，通知所有观察者
        publishEvent(new ContextRefreshedEvent(this));
    }
    
    // 发布事件：广播器通知所有观察者
    protected void publishEvent(ApplicationEvent event) {
        applicationEventMulticaster.multicastEvent(event);  // 遍历观察者列表，逐个执行
    }
}
```

**<font style="color:rgb(15, 17, 21);">以上程序第四步，Spring 会通知所有的监听器：“容器已经启动完成了”，监听器（监听器是程序员自定义的）收到后可以执行一些初始化后的业务逻辑</font>**<font style="color:rgb(15, 17, 21);">，比如缓存预热、启动后的日志记录、或者启动一个定时任务等。</font>

## 策略模式

**<font style="color:rgb(15, 17, 21);">策略模式就是面向接口编程，用不同的实现类封装不同的算法，运行时通过切换实现类来改变行为，实现"开闭原则"（对扩展开放，对修改关闭）。</font>**

**Resource 资源加载策略**

```java
// 策略接口
org.springframework.core.io.ResourceLoader

// 具体策略实现
ClassPathResourceLoader     // 类路径加载
FileSystemResourceLoader    // 文件系统加载  
UrlResourceLoader          // 网络资源加载
ServletContextResourceLoader // Web应用加载
```

Spring 根据资源路径的前缀（`classpath:`、`file:`、`http:`）自动选择不同的加载策略。

**事务管理策略**

```java
// 策略接口
org.springframework.transaction.PlatformTransactionManager

// 具体策略
DataSourceTransactionManager    // JDBC事务
JpaTransactionManager          // JPA事务
HibernateTransactionManager    // Hibernate事务
JtaTransactionManager          // 分布式事务
```

根据不同的数据访问技术，选择对应的事务管理实现。

**特点：**

* 都有统一的策略接口
* 多个具体实现类
* 根据运行时条件动态选择策略

## 模板方法模式

Spring中的JdbcTemplate类就是一个模板类。它就是一个模板方法设计模式的体现。在模板类的模板方法execute中编写核心算法，具体的实现步骤在子类中完成。


> 更新: 2026-07-14 22:44:20  
> 原文: <https://www.yuque.com/dujubin/java/lyvg9x9hf3u22s7e>

