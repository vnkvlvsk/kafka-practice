package org.example.service.impl;

import org.example.Order;
import org.example.Product;
import org.example.dto.OrderRequest;
import org.example.dto.OrderResponse;
import org.example.producer.OrderProducer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderProducer orderProducer;

    @InjectMocks
    private OrderServiceImpl orderService;

    private final OrderRequest request = new OrderRequest(
            "Ленина 1",
            "Иван",
            "+375291112233",
            List.of(new Product("1", "Маргарита"))
    );

    @Test
    void createOrder_returnsDataFromRequest() {
        OrderResponse response = orderService.createOrder(request);

        assertEquals("Ленина 1", response.deliveryAddress());
        assertEquals("Иван", response.name());
        assertEquals("+375291112233", response.phone());
        assertEquals(request.products(), response.products());
    }

    @Test
    void createOrder_generatesIdAndCreationTime() {
        OrderResponse response = orderService.createOrder(request);

        assertNotNull(response.orderId());
        assertNotNull(response.createdAt());
    }

    @Test
    void createOrder_sendsSameOrderToProducer() {
        OrderResponse response = orderService.createOrder(request);

        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderProducer).sendOrder(captor.capture());
        Order sentOrder = captor.getValue();

        assertEquals(response.orderId(), sentOrder.orderId());
        assertEquals(response.createdAt(), sentOrder.createdAt());
        assertEquals("Ленина 1", sentOrder.deliveryAddress());
    }
}
