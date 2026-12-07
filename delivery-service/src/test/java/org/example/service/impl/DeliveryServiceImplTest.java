package org.example.service.impl;

import org.example.Order;
import org.example.Product;
import org.example.dto.DeliveryOrder;
import org.example.dto.DeliveryStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeliveryServiceImplTest {

    private final DeliveryServiceImpl deliveryService = new DeliveryServiceImpl();

    private final Order order = new Order(
            UUID.randomUUID(),
            "Ленина 1",
            "Иван",
            "+375291112233",
            List.of(new Product("1", "Маргарита")),
            LocalDateTime.of(2026, 12, 1, 12, 0)
    );

    @Test
    void process_keepsDataFromOrder() {
        DeliveryOrder result = deliveryService.process(order);

        assertEquals(order.orderId(), result.orderId());
        assertEquals(order.deliveryAddress(), result.deliveryAddress());
        assertEquals(order.name(), result.name());
        assertEquals(order.phone(), result.phone());
        assertEquals(order.products(), result.products());
        assertEquals(order.createdAt(), result.createdAt());
    }

    @Test
    void process_setsStatusAccepted() {
        DeliveryOrder result = deliveryService.process(order);

        assertEquals(DeliveryStatus.ACCEPTED, result.deliveryStatus());
    }

    @Test
    void process_setsDeliveryTimeInOneHour() {
        LocalDateTime before = LocalDateTime.now();
        DeliveryOrder result = deliveryService.process(order);
        LocalDateTime after = LocalDateTime.now();

        assertFalse(result.estimatedDeliveryTime().isBefore(before.plusHours(1)));
        assertTrue(result.estimatedDeliveryTime().isBefore(after.plusHours(1).plusSeconds(1)));
    }
}
