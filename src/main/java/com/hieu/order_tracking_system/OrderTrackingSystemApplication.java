package com.hieu.order_tracking_system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;


@SpringBootApplication
public class OrderTrackingSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderTrackingSystemApplication.class, args);
    }

}
