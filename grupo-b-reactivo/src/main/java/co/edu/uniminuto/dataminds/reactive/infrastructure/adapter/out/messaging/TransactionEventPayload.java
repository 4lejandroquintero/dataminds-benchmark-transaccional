package co.edu.uniminuto.dataminds.reactive.infrastructure.adapter.out.messaging;

import co.edu.uniminuto.dataminds.reactive.domain.model.Transaction;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record TransactionEventPayload(
        UUID transactionId,
        String externalReference,
        String sourceAccount,
        String targetAccount,
        BigDecimal amount,
        String currency,
        String status,
        String originArchitecture,
        OffsetDateTime createdAt,
        String failureReason
) {
    public static TransactionEventPayload fromDomain(Transaction tx, String failureReason) {
        return new TransactionEventPayload(
                tx.getId(),
                tx.getExternalReference(),
                tx.getSourceAccount(),
                tx.getTargetAccount(),
                tx.getAmount(),
                tx.getCurrency(),
                tx.getStatus().name(),
                tx.getOriginArchitecture(),
                tx.getCreatedAt(),
                failureReason
        );
    }
}
