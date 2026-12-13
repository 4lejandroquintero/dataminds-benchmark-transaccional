package co.edu.uniminuto.dataminds.reactive.infrastructure.adapter.out.persistence.repository;

import co.edu.uniminuto.dataminds.reactive.domain.model.Transaction;
import co.edu.uniminuto.dataminds.reactive.domain.model.TransactionStatus;
import co.edu.uniminuto.dataminds.reactive.domain.port.out.TransactionRepositoryPort;
import co.edu.uniminuto.dataminds.reactive.infrastructure.adapter.out.persistence.entity.TransactionEntity;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
public class TransactionR2dbcAdapter implements TransactionRepositoryPort {

    private final ReactiveTransactionR2dbcRepository r2dbcRepository;

    public TransactionR2dbcAdapter(ReactiveTransactionR2dbcRepository r2dbcRepository) {
        this.r2dbcRepository = r2dbcRepository;
    }

    @Override
    public Mono<Transaction> save(Transaction transaction) {
        TransactionEntity entity = new TransactionEntity(
                transaction.getId(),
                transaction.getExternalReference(),
                transaction.getSourceAccount(),
                transaction.getTargetAccount(),
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getStatus().name(),
                transaction.getOriginArchitecture(),
                transaction.getCreatedAt(),
                true
        );
        return r2dbcRepository.save(entity).map(this::toDomain);
    }

    @Override
    public Mono<Transaction> findById(UUID id) {
        return r2dbcRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Mono<Transaction> findByExternalReference(String externalReference) {
        return r2dbcRepository.findByExternalReference(externalReference).map(this::toDomain);
    }

    private Transaction toDomain(TransactionEntity entity) {
        return new Transaction(
                entity.getId(),
                entity.getExternalReference(),
                entity.getSourceAccount(),
                entity.getTargetAccount(),
                entity.getAmount(),
                entity.getCurrency(),
                TransactionStatus.valueOf(entity.getStatus()),
                entity.getOriginArchitecture(),
                entity.getCreatedAt()
        );
    }
}
