package com.ypc.payment_service.repository;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import com.ypc.payment_service.entity.PaymentEntity;

/**
 * Repository for CRUD operations on payment records.
 */
public interface PaymentRepository extends JpaRepository<PaymentEntity, UUID> {

}
