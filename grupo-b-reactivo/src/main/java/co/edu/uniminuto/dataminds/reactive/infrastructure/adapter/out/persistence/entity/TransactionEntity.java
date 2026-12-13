package co.edu.uniminuto.dataminds.reactive.infrastructure.adapter.out.persistence.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Table("transactions")
public class TransactionEntity implements Persistable<UUID> {

    @Id
    private UUID id;

    @Column("external_reference")
    private String externalReference;

    @Column("source_account")
    private String sourceAccount;

    @Column("target_account")
    private String targetAccount;

    @Column("amount")
    private BigDecimal amount;

    @Column("currency")
    private String currency;

    @Column("status")
    private String status;

    @Column("origin_architecture")
    private String originArchitecture;

    @Column("created_at")
    private OffsetDateTime createdAt;

    @Transient
    private boolean newEntity;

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
                             OffsetDateTime createdAt,
                             boolean newEntity) {
        this.id = id;
        this.externalReference = externalReference;
        this.sourceAccount = sourceAccount;
        this.targetAccount = targetAccount;
        this.amount = amount;
        this.currency = currency;
        this.status = status;
        this.originArchitecture = originArchitecture;
        this.createdAt = createdAt;
        this.newEntity = newEntity;
    }

    @Override
    public UUID getId() { return id; }

    @Override
    public boolean isNew() { return newEntity; }

    public String getExternalReference() { return externalReference; }
    public String getSourceAccount() { return sourceAccount; }
    public String getTargetAccount() { return targetAccount; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public String getStatus() { return status; }
    public String getOriginArchitecture() { return originArchitecture; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
