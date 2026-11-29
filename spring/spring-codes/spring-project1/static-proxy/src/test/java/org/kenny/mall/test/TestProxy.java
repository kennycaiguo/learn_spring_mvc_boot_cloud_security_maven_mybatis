package org.kenny.mall.test;

import org.junit.jupiter.api.Test;
import org.kenny.mall.service.OrderService;
import org.kenny.mall.service.impl.OrderServiceImpl;
import org.kenny.mall.service.impl.OrderServiceProxy;

public class TestProxy {
    @Test
    public void test(){
        OrderService orderService = new OrderServiceProxy(new OrderServiceImpl());
        orderService.generate();
        orderService.detail();
        orderService.modify();

    }
}
