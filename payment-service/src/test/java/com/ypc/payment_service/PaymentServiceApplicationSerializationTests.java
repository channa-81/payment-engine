package com.ypc.payment_service;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.ypc.payment_service.responseDtos.PaymentResponse;

class PaymentServiceApplicationSerializationTests {

    @Test
    void serializesInstantAsIso8601() throws Exception {
        var response = new PaymentResponse(
                UUID.randomUUID(),
                "account-1",
                "merchant-1",
                new BigDecimal("12.34"),
                "USD",
                "SUCCEEDED",
                "gateway-1",
                Instant.parse("2027-01-02T00:00:00Z"));

        String json = new PaymentServiceApplication().objectMapper().writeValueAsString(response);

        assertTrue(json.contains("\"createAt\":\"2027-01-02T00:00:00Z\""));
    }
}
