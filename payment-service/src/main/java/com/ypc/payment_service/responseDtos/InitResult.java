package com.ypc.payment_service.responseDtos;

import java.util.UUID;

public record InitResult(
    PaymentResponse cachedResponse, 
    UUID paymentId
) 
{}
