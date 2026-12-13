package co.edu.uniminuto.dataminds.sincrono.application.service;

import co.edu.uniminuto.dataminds.sincrono.domain.exception.TransactionNotFoundException;
import co.edu.uniminuto.dataminds.sincrono.domain.model.Transaction;
import co.edu.uniminuto.dataminds.sincrono.domain.model.TransactionStatus;
import co.edu.uniminuto.dataminds.sincrono.domain.port.out.TransactionRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepositoryPort repositoryPort;

    private TransactionService transactionService;

    @BeforeEach
    void setUp() {
        transactionService = new TransactionService(repositoryPort);
    }

    @Test
    void shouldRegisterNewTransactionSynchronously() {
        when(repositoryPort.findByExternalReference("TX-SYNC-001")).thenReturn(Optional.empty());
        when(repositoryPort.save(any(Transaction.class))).thenAnswer(inv -> inv.getArgument(0));

        Transaction result = transactionService.registerTransaction(
                "TX-SYNC-001", "1001", "2002", new BigDecimal("80000.00"), "cop");

        assertThat(result.getExternalReference()).isEqualTo("TX-SYNC-001");
        assertThat(result.getStatus()).isEqualTo(TransactionStatus.PROCESSED);
        assertThat(result.getOriginArchitecture()).isEqualTo("GRUPO_A_SINC");
        assertThat(result.getCurrency()).isEqualTo("COP");
        verify(repositoryPort).save(any(Transaction.class));
    }

    @Test
    void shouldReturnExistingTransactionWhenReferenceIsDuplicated() {
        Transaction existing = Transaction.createNew("TX-SYNC-DUP", "1001", "2002", new BigDecimal("20000.00"), "COP");
        when(repositoryPort.findByExternalReference("TX-SYNC-DUP")).thenReturn(Optional.of(existing));

        Transaction result = transactionService.registerTransaction(
                "TX-SYNC-DUP", "1001", "2002", new BigDecimal("20000.00"), "COP");

        assertThat(result).isEqualTo(existing);
        verify(repositoryPort, never()).save(any());
    }

    @Test
    void shouldThrowNotFoundWhenIdDoesNotExist() {
        UUID missingId = UUID.randomUUID();
        when(repositoryPort.findById(missingId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transactionService.getById(missingId))
                .isInstanceOf(TransactionNotFoundException.class);
    }
}
