package org.kenny.proxy.service.impl;

import org.kenny.proxy.service.ProductService;

import java.util.concurrent.TimeUnit;

public class ProductServiceImpl implements ProductService {
    @Override
    public String getProductName() {
        //模拟耗时操作
        try {
            TimeUnit.SECONDS.sleep(3);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        System.out.println("获取商品名称....");
        return "IPhone17 xs Max";
    }

    @Override
    public void deleteById(int id) {
        //模拟耗时操作
        try {
            TimeUnit.SECONDS.sleep(2);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        System.out.println("正在删除Id为："+id+"的产品...");
    }
}
