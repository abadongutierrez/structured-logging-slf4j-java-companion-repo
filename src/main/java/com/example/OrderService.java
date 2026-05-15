package com.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

public class OrderService {
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    public void placeOrder(String orderId, String userId, double amount) {
        MDC.put("orderId", orderId);
        MDC.put("userId", userId);
        try {
            log.info("Order placed: amount={}", amount);
            log.info("Order confirmed");
        } finally {
            MDC.remove("orderId");
            MDC.remove("userId");
        }
    }
}
