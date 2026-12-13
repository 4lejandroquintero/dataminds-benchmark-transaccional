package co.edu.uniminuto.dataminds.reactive.infrastructure.adapter.in.web.dto;

import co.edu.uniminuto.dataminds.reactive.domain.model.Transaction;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record TransactionResponse(
        UUID id,
        String externalReference,
        String sourceAccount,
        String targetAccount,
        BigDecimal amount,
        String currency,
        String status,
        String originArchitecture,
        OffsetDateTime createdAt
) {
    public static TransactionResponse fromDomain(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getExternalReference(),
                transaction.getSourceAccount(),
                transaction.getTargetAccount(),
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getStatus().name(),
                transaction.getOriginArchitecture(),
                transaction.getCreatedAt()
        );
    }
}
