package com.aishwarya.paymentservice.controller;

import com.aishwarya.paymentservice.entity.Payment;
import com.aishwarya.paymentservice.service.PaymentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PaymentController.class)
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PaymentService paymentService;

    @Test
    void returnsPaymentForKnownOrder() throws Exception {
        when(paymentService.findPaymentHistoryByOrderId(201))
                .thenReturn(new Payment(1, "success", "txn-1", 201, 3000));

        mockMvc.perform(get("/payment/201"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(201));
    }

    @Test
    void returnsNotFoundForUnknownOrder() throws Exception {
        when(paymentService.findPaymentHistoryByOrderId(9999)).thenReturn(null);

        mockMvc.perform(get("/payment/9999"))
                .andExpect(status().isNotFound());
    }
}
