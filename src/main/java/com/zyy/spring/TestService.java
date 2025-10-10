package com.zyy.spring;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
public class TestService {

    public void order(){
        System.out.println("下了订单，通知其他相关服务处理后续事宜");
        MyEvent event = new MyEvent("订单通知来啦");
        MyEventPublisher publisher = new MyEventPublisher();
        publisher.publicEvent(event);
    }
}
