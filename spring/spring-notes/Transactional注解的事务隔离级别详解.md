Spring 的 `@Transactional` 注解通过 `isolation` 属性指定事务隔离级别，共包含 **5 个枚举值**（对应底层数据库的 4 种标准隔离级别 + 1 个默认跟随数据库的选项）。具体细节可参考 [Spring 事务详解 | JavaGuide](https://www.google.com/goto?url=CAESgwEBxCJF15yZ2OyAHbRyNvbD0_ZxbAIuGfU237zJuJl-_zkGL16BQ7FlUyxwojmvgNSf79OTWS3f4NE81dr3ao_9PA3tjxaNebNBYyGnWfk-FBCP8OVrP0fdHVE-JDl1pcLa1T-a88CgXoi7qVElmFO-s_EfYQl1s_oBDY8IyeXUtiPlGg)。 [[1](https://www.google.com/goto?url=CAESgwEBxCJF15yZ2OyAHbRyNvbD0_ZxbAIuGfU237zJuJl-_zkGL16BQ7FlUyxwojmvgNSf79OTWS3f4NE81dr3ao_9PA3tjxaNebNBYyGnWfk-FBCP8OVrP0fdHVE-JDl1pcLa1T-a88CgXoi7qVElmFO-s_EfYQl1s_oBDY8IyeXUtiPlGg), [2](https://www.google.com/goto?url=CAESYgHEIkXXeABSjzEVm_3ssNMFsY1fELNZOGnBkZ0JRHzPcxmEdaCvn1Wx-HAHlOM9lUSjgL7gIOcMOUj4E9ko2iDsDRnocdHUm70rF1-P9QFTqwFJbgfg6DYxLj3pW6JylqZR), [3](https://www.google.com/goto?url=CAESawHEIkXXZjlrgZbp6W4Xh5nyKfLyLls7cj9m1sNlgnybTuvcHXXnEnZzqj0gFqYlQVorQnjJCjjQ6udeMEfuv-JwH3hOYRhDcueyxP4Haw6wwq8vTyEqiTF9OBZLqSud5cWaYnMboFHgZb33)]

1. 并发读写的 3 类常见问题

在了解隔离级别前，先明确并发事务可能引发的现象： [[1](https://www.google.com/goto?url=CAESawHEIkXXZjlrgZbp6W4Xh5nyKfLyLls7cj9m1sNlgnybTuvcHXXnEnZzqj0gFqYlQVorQnjJCjjQ6udeMEfuv-JwH3hOYRhDcueyxP4Haw6wwq8vTyEqiTF9OBZLqSud5cWaYnMboFHgZb33)]

- **脏读（Dirty Read）**：一个事务读到了另一个事务**尚未提交**的修改（如果对方回滚，读到的数据就是无效的）。
- **不可重复读（Non-repeatable Read）**：同一事务内多次读取同一行数据，期间另一个事务**提交了修改或删除**，导致前后读取结果不一致。
- **幻读（Phantom Read）**：同一事务内按相同条件查询，期间另一个事务**提交了新增（或删除）的数据行**，导致结果集条数发生变化。
- `@Transactional` 的 5 种隔离级别

| 隔离级别（`Isolation` 枚举） | 脏读       | 不可重复读 | 幻读       | 并发性能与说明                                               |
| ---------------------------- | ---------- | ---------- | ---------- | ------------------------------------------------------------ |
| **`DEFAULT`**（默认）        | 跟随数据库 | 跟随数据库 | 跟随数据库 | 使用底层数据库默认隔离级别（如 MySQL InnoDB 默认为 `REPEATABLE_READ`，Oracle/PostgreSQL 常为 `READ_COMMITTED`）。 |
| **`READ_UNCOMMITTED`**       | 可能       | 可能       | 可能       | 隔离度最低，性能最高，但数据安全风险最大，生产环境极少用。   |
| **`READ_COMMITTED`**         | 防止       | 可能       | 可能       | 只能读取已提交的数据；常见于对一致性要求适中、追求较高并发的场景。 |
| **`REPEATABLE_READ`**        | 防止       | 防止       | 可能*      | 保证同一事务内多次读取同一记录结果一致（MySQL InnoDB 借助 MVCC 与间隙锁等机制在多数场景下可进一步缓解幻读）。 |
| **`SERIALIZABLE`**           | 防止       | 防止       | 防止       | 最高隔离级别，通过串行化/强加锁控制，安全性最高但并发吞吐最低。 |

更多原理与常见误区也可查看 [Spring事务注解传播行为与隔离级别详解 - OSCHINA](https://www.google.com/goto?url=CAESagHEIkXX1G13i6lZfvTRfnpalRXB9d-lUepQimatCxR_LiP2Jujg6gztKIrjxUamXpRFnrdlTGgEv3bsWW_MtdPRlRcQQoPY_ppSQwpZtPN2fT4xKju4WUuSUg6Uy1scf9PTwqFzlhqCbas)。

3. 代码示例与使用要点

java

```
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void queryOrder() {
        // 业务逻辑
    }
}
```

  

- **隔离级别依赖底层数据库支持**：Spring 最终会将隔离级别设置传递到数据库连接/事务管理器，若底层数据库或存储引擎不支持某种级别，实际表现会受数据库实现限制。 
- **注意与传播行为配合**：`isolation` 仅在开启新事务时生效；若当前已存在事务且传播行为为 `REQUIRED`，通常会沿用外层事务上下文，不会单独“降级”或“升级”已有事务的隔离级别。
- **代理与异常规则**：`@Transactional` 基于 AOP 代理生效（同类内部直接调用 `this.xxx()` 可能导致注解不生效），默认仅对 `RuntimeException` 和 `Error` 触发回滚。