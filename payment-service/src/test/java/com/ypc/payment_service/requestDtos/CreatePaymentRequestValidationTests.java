package com.ypc.payment_service.requestDtos;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import jakarta.validation.Validation;

class CreatePaymentRequestValidationTests {

    @Test
    void amountMustBePresentAndAtLeastOneCent() {
        try (var validatorFactory = Validation.buildDefaultValidatorFactory()) {
            var validator = validatorFactory.getValidator();

            assertTrue(validator.validate(request(new BigDecimal("12.34"))).isEmpty());
            assertFalse(validator.validate(request(null)).isEmpty());
            assertFalse(validator.validate(request(new BigDecimal("0.001"))).isEmpty());
        }
    }

    private CreatePaymentRequest request(BigDecimal amount) {
        return new CreatePaymentRequest("account-1", "merchant-1", amount, "USD");
    }
}
