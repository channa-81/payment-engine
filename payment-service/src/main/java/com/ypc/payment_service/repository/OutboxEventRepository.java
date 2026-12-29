package com.ypc.payment_service.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import com.ypc.payment_service.entity.OutboxEventEntity;

/**
 * Repository for managing transactional outbox events.
 */
public interface OutboxEventRepository extends JpaRepository<OutboxEventEntity, UUID> {

    List<OutboxEventEntity> findTop50ByStatusOrderByCreatedAtAsc(String string);

}
