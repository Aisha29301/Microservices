package com.aishwarya.orderservice.service;

import com.aishwarya.orderservice.common.Payment;
import com.aishwarya.orderservice.common.TransactionRequest;
import com.aishwarya.orderservice.common.TransactionResponse;
import com.aishwarya.orderservice.entity.Order;
import com.aishwarya.orderservice.respository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private OrderService orderService;

    @Test
    void chargesUnitPriceTimesQuantity() {
        when(restTemplate.postForObject(anyString(), any(Payment.class), eq(Payment.class)))
                .thenAnswer(invocation -> {
                    Payment sent = invocation.getArgument(1);
                    sent.setPaymentStatus("success");
                    return sent;
                });
        Order order = new Order(201, "Keyboard", 2, 1500);

        TransactionResponse response = orderService.saveOrder(new TransactionRequest(order, new Payment()));

        assertEquals(3000, response.getAmount());
        verify(orderRepository).save(order);
    }
}
