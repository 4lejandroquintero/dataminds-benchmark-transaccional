package co.edu.uniminuto.dataminds.reactive.domain.port.out;

import co.edu.uniminuto.dataminds.reactive.domain.model.Transaction;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface TransactionRepositoryPort {
    Mono<Transaction> save(Transaction transaction);
    Mono<Transaction> findById(UUID id);
    Mono<Transaction> findByExternalReference(String externalReference);
}
