package co.edu.uniminuto.dataminds.reactive.application.service;

import co.edu.uniminuto.dataminds.reactive.domain.exception.TransactionNotFoundException;
import co.edu.uniminuto.dataminds.reactive.domain.model.Transaction;
import co.edu.uniminuto.dataminds.reactive.domain.model.TransactionStatus;
import co.edu.uniminuto.dataminds.reactive.domain.port.in.TransactionUseCase;
import co.edu.uniminuto.dataminds.reactive.domain.port.out.TransactionEventPublisherPort;
import co.edu.uniminuto.dataminds.reactive.domain.port.out.TransactionRepositoryPort;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Service
public class TransactionService implements TransactionUseCase {

    private static final Logger log = LoggerFactory.getLogger(TransactionService.class);

    private final TransactionRepositoryPort repositoryPort;
    private final TransactionEventPublisherPort eventPublisherPort;

    public TransactionService(TransactionRepositoryPort repositoryPort,
                              TransactionEventPublisherPort eventPublisherPort) {
        this.repositoryPort = repositoryPort;
        this.eventPublisherPort = eventPublisherPort;
    }

    @Override
    @CircuitBreaker(name = "transactionIngestion", fallbackMethod = "fallbackRegisterTransaction")
    public Mono<Transaction> registerTransaction(String externalReference,
                                                 String sourceAccount,
                                                 String targetAccount,
                                                 BigDecimal amount,
                                                 String currency) {
        return repositoryPort.findByExternalReference(externalReference)
                .switchIfEmpty(Mono.defer(() -> {
                    Transaction transaction = Transaction.createNew(
                            externalReference,
                            sourceAccount,
                            targetAccount,
                            amount,
                            currency
                    );
                    return repositoryPort.save(transaction)
                            .flatMap(saved -> eventPublisherPort.publishProcessedEvent(saved)
                                    .thenReturn(saved));
                }));
    }

    @Override
    public Mono<Transaction> getById(UUID id) {
        return repositoryPort.findById(id)
                .switchIfEmpty(Mono.error(new TransactionNotFoundException(id)));
    }

    public Mono<Transaction> fallbackRegisterTransaction(String externalReference,
                                                         String sourceAccount,
                                                         String targetAccount,
                                                         BigDecimal amount,
                                                         String currency,
                                                         Throwable cause) {
        log.warn("CircuitBreaker activado para referencia {}: {}", externalReference, cause.getMessage());

        Transaction queuedTransaction = new Transaction(
                UUID.randomUUID(),
                externalReference,
                sourceAccount,
                targetAccount,
                amount,
                currency.toUpperCase(),
                TransactionStatus.QUEUED,
                "GRUPO_B_REAC",
                OffsetDateTime.now(ZoneOffset.UTC)
        );

        return eventPublisherPort.publishToDeadLetterTopic(queuedTransaction, cause.getMessage())
                .thenReturn(queuedTransaction);
    }
}
