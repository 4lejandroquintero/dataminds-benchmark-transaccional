package co.edu.uniminuto.dataminds.reactive.application.service;

import co.edu.uniminuto.dataminds.reactive.domain.exception.TransactionNotFoundException;
import co.edu.uniminuto.dataminds.reactive.domain.model.Transaction;
import co.edu.uniminuto.dataminds.reactive.domain.model.TransactionStatus;
import co.edu.uniminuto.dataminds.reactive.domain.port.out.TransactionEventPublisherPort;
import co.edu.uniminuto.dataminds.reactive.domain.port.out.TransactionRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepositoryPort repositoryPort;

    @Mock
    private TransactionEventPublisherPort eventPublisherPort;

    private TransactionService transactionService;

    @BeforeEach
    void setUp() {
        transactionService = new TransactionService(repositoryPort, eventPublisherPort);
    }

    @Test
    void shouldRegisterAndPublishNewTransactionReactively() {
        when(repositoryPort.findByExternalReference("TX-TEST-001")).thenReturn(Mono.empty());
        when(repositoryPort.save(any(Transaction.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));
        when(eventPublisherPort.publishProcessedEvent(any(Transaction.class))).thenReturn(Mono.empty());

        StepVerifier.create(transactionService.registerTransaction(
                        "TX-TEST-001", "1001", "2002", new BigDecimal("50000.00"), "cop"))
                .expectNextMatches(tx ->
                        tx.getExternalReference().equals("TX-TEST-001")
                                && tx.getStatus() == TransactionStatus.PROCESSED
                                && tx.getOriginArchitecture().equals("GRUPO_B_REAC")
                                && tx.getCurrency().equals("COP"))
                .verifyComplete();

        verify(repositoryPort).save(any(Transaction.class));
        verify(eventPublisherPort).publishProcessedEvent(any(Transaction.class));
    }

    @Test
    void shouldReturnExistingTransactionWhenExternalReferenceIsDuplicated() {
        Transaction existing = Transaction.createNew("TX-DUP-001", "1001", "2002", new BigDecimal("10000.00"), "COP");
        when(repositoryPort.findByExternalReference("TX-DUP-001")).thenReturn(Mono.just(existing));

        StepVerifier.create(transactionService.registerTransaction(
                        "TX-DUP-001", "1001", "2002", new BigDecimal("10000.00"), "COP"))
                .expectNext(existing)
                .verifyComplete();

        verify(repositoryPort, never()).save(any());
        verify(eventPublisherPort, never()).publishProcessedEvent(any());
    }

    @Test
    void shouldEmitNotFoundErrorWhenTransactionDoesNotExist() {
        UUID missingId = UUID.randomUUID();
        when(repositoryPort.findById(missingId)).thenReturn(Mono.empty());

        StepVerifier.create(transactionService.getById(missingId))
                .expectError(TransactionNotFoundException.class)
                .verify();
    }

    @Test
    void shouldRouteToDeadLetterTopicWhenFallbackIsTriggered() {
        when(eventPublisherPort.publishToDeadLetterTopic(any(Transaction.class), any()))
                .thenReturn(Mono.empty());

        StepVerifier.create(transactionService.fallbackRegisterTransaction(
                        "TX-FALLBACK-001", "1001", "2002", new BigDecimal("75000.00"), "COP",
                        new RuntimeException("Database timeout")))
                .expectNextMatches(tx ->
                        tx.getExternalReference().equals("TX-FALLBACK-001")
                                && tx.getStatus() == TransactionStatus.QUEUED)
                .verifyComplete();

        verify(eventPublisherPort).publishToDeadLetterTopic(any(Transaction.class), any());
    }
}
