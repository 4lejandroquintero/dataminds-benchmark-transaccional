package co.edu.uniminuto.dataminds.reactive.infrastructure.adapter.out.persistence.repository;

import co.edu.uniminuto.dataminds.reactive.infrastructure.adapter.out.persistence.entity.TransactionEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface ReactiveTransactionR2dbcRepository extends ReactiveCrudRepository<TransactionEntity, UUID> {
    Mono<TransactionEntity> findByExternalReference(String externalReference);
}
