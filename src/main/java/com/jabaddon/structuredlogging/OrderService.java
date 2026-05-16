package com.jabaddon.structuredlogging;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class OrderService {
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    public void placeOrder(String orderId, String userId, double amount) {
        try (var ignored = Mdc.with(Map.of("orderId", orderId, "userId", userId))) {
            log.info("Order placed: amount={}", amount);
            confirmOrder();
            log.info("Order confirmed");
        }
    }

    private void confirmOrder() {
        log.info("Confirming order...");
    }
}
