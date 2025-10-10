package com.zyy.spring;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class OtherServer {

    @EventListener
    public void handleServerEvent(MyEvent event){
        System.out.println("收到消息，处理信息：" + event.getSource().toString());
    }
}
