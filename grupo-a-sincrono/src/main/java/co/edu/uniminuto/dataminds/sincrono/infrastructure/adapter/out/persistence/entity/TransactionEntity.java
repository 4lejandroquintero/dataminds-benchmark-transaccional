package co.edu.uniminuto.dataminds.sincrono.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "transactions")
public class TransactionEntity {

    @Id
    private UUID id;

    @Column(name = "external_reference", nullable = false, unique = true, length = 64)
    private String externalReference;

    @Column(name = "source_account", nullable = false, length = 32)
    private String sourceAccount;

    @Column(name = "target_account", nullable = false, length = 32)
    private String targetAccount;

    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "origin_architecture", nullable = false, length = 20)
    private String originArchitecture;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public TransactionEntity() {
    }

    public TransactionEntity(UUID id,
                             String externalReference,
                             String sourceAccount,
                             String targetAccount,
                             BigDecimal amount,
                             String currency,
                             String status,
                             String originArchitecture,
                             OffsetDateTime createdAt) {
        this.id = id;
        this.externalReference = externalReference;
        this.sourceAccount = sourceAccount;
        this.targetAccount = targetAccount;
        this.amount = amount;
        this.currency = currency;
        this.status = status;
        this.originArchitecture = originArchitecture;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public String getExternalReference() { return externalReference; }
    public String getSourceAccount() { return sourceAccount; }
    public String getTargetAccount() { return targetAccount; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public String getStatus() { return status; }
    public String getOriginArchitecture() { return originArchitecture; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
