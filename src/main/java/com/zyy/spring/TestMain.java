package com.zyy.spring;

import org.springframework.context.ApplicationEventPublisher;

public class TestMain {
    public static void main(String[] args) throws InstantiationException, IllegalAccessException {
        TestService service = new TestService();
        service.order();
    }
}
