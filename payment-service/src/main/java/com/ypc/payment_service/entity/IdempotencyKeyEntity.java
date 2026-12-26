package com.ypc.payment_service.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;

/**
 * Stores the result of a payment request to support idempotent retries.
 *
 * <p>Each row is identified by the caller-provided idempotency key and may be
 * reused until its expiration time while the original request hash remains unchanged.</p>
 */
@Entity
@Table(name = "idempotency_keys")
public class IdempotencyKeyEntity {

    // Caller-provided key used to identify repeated payment requests.
    @Id
    @Column(name = "idempotency_key", length = 128)
    private String idempotencyKey;

    // Deterministic hash of the original request used to detect conflicting retries.
    @Column(name = "request_hash", nullable = false, length = 64)
    private String requestHash;

    // Processing state of the idempotent request.
    @Column(nullable = false, length = 20)
    private String status;

    // HTTP status or other result code returned by the original request.
    @Column(name = "response_code")
    private Integer responseCode;

    // JSON representation of the original response body.
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "response_body", columnDefinition = "jsonb")
    private String responseBody;

    // Time at which this idempotency record was created.
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    // Time after which this record is no longer eligible for reuse.
    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    public String getIdempotencyKey() { return idempotencyKey; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }

    public String getRequestHash() { return requestHash; }
    public void setRequestHash(String requestHash) { this.requestHash = requestHash; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getResponseCode() { return responseCode; }
    public void setResponseCode(Integer responseCode) { this.responseCode = responseCode; }

    public String getResponseBody() { return responseBody; }
    public void setResponseBody(String responseBody) { this.responseBody = responseBody; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }
}
