package com.example;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Demonstrates MDC context attachment using the Mdc utility class.
 * Tutorial section 4: Adding Context with MDC — Step 2 (final form).
 */
public class OrderService {
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    public void placeOrder(String orderId, String userId, double amount) {
        try (var ctx = Mdc.with(Map.of("orderId", orderId, "userId", userId))) {
            log.info("Order placed: amount={}", amount);
            log.info("Order confirmed");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
