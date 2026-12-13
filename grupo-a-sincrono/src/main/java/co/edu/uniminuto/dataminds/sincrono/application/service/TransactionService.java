package co.edu.uniminuto.dataminds.sincrono.application.service;

import co.edu.uniminuto.dataminds.sincrono.domain.exception.TransactionNotFoundException;
import co.edu.uniminuto.dataminds.sincrono.domain.model.Transaction;
import co.edu.uniminuto.dataminds.sincrono.domain.port.in.TransactionUseCase;
import co.edu.uniminuto.dataminds.sincrono.domain.port.out.TransactionRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class TransactionService implements TransactionUseCase {

    private final TransactionRepositoryPort repositoryPort;

    public TransactionService(TransactionRepositoryPort repositoryPort) {
        this.repositoryPort = repositoryPort;
    }

    @Override
    @Transactional
    public Transaction registerTransaction(String externalReference,
                                           String sourceAccount,
                                           String targetAccount,
                                           BigDecimal amount,
                                           String currency) {
        return repositoryPort.findByExternalReference(externalReference)
                .orElseGet(() -> {
                    Transaction transaction = Transaction.createNew(
                            externalReference,
                            sourceAccount,
                            targetAccount,
                            amount,
                            currency
                    );
                    return repositoryPort.save(transaction);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public Transaction getById(UUID id) {
        return repositoryPort.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException(id));
    }
}
