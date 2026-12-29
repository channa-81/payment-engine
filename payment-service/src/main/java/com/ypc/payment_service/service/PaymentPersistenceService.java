package com.ypc.payment_service.service;

import java.util.UUID;

import com.ypc.payment_service.requestDtos.CreatePaymentRequest;
import com.ypc.payment_service.responseDtos.InitResult;
import com.ypc.payment_service.responseDtos.PaymentResponse;

public interface PaymentPersistenceService {
    
    InitResult  initiatePayment(String idempotencyKey, 
                                        String requestHash, 
                                        CreatePaymentRequest request);
    PaymentResponse finalizePayment(UUID paymentId,
                                           String idempotencyKey,
                                           String status,
                                           String gatewayRef,
                                           String failureReason);
        
}
