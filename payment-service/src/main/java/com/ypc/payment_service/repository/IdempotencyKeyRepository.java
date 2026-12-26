package com.ypc.payment_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.ypc.payment_service.entity.IdempotencyKeyEntity;

/**
 * Repository for persisting and retrieving idempotency records by their caller-provided key.
 */
public interface IdempotencyKeyRepository extends JpaRepository<IdempotencyKeyEntity, String> {

}
