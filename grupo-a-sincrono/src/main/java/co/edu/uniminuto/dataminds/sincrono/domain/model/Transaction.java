package co.edu.uniminuto.dataminds.sincrono.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

public class Transaction {

    private final UUID id;
    private final String externalReference;
    private final String sourceAccount;
    private final String targetAccount;
    private final BigDecimal amount;
    private final String currency;
    private final TransactionStatus status;
    private final String originArchitecture;
    private final OffsetDateTime createdAt;

    public Transaction(UUID id,
                       String externalReference,
                       String sourceAccount,
                       String targetAccount,
                       BigDecimal amount,
                       String currency,
                       TransactionStatus status,
                       String originArchitecture,
                       OffsetDateTime createdAt) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto de la transaccion debe ser mayor a cero");
        }
        if (sourceAccount != null && sourceAccount.equals(targetAccount)) {
            throw new IllegalArgumentException("La cuenta origen y destino no pueden ser iguales");
        }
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

    public static Transaction createNew(String externalReference,
                                        String sourceAccount,
                                        String targetAccount,
                                        BigDecimal amount,
                                        String currency) {
        return new Transaction(
                UUID.randomUUID(),
                externalReference,
                sourceAccount,
                targetAccount,
                amount,
                currency.toUpperCase(),
                TransactionStatus.PROCESSED,
                "GRUPO_A_SINC",
                OffsetDateTime.now(ZoneOffset.UTC)
        );
    }

    public UUID getId() { return id; }
    public String getExternalReference() { return externalReference; }
    public String getSourceAccount() { return sourceAccount; }
    public String getTargetAccount() { return targetAccount; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public TransactionStatus getStatus() { return status; }
    public String getOriginArchitecture() { return originArchitecture; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
