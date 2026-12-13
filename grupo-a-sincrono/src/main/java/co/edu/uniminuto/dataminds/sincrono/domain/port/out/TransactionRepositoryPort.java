package co.edu.uniminuto.dataminds.sincrono.domain.port.out;

import co.edu.uniminuto.dataminds.sincrono.domain.model.Transaction;

import java.util.Optional;
import java.util.UUID;

public interface TransactionRepositoryPort {
    Transaction save(Transaction transaction);
    Optional<Transaction> findById(UUID id);
    Optional<Transaction> findByExternalReference(String externalReference);
}
