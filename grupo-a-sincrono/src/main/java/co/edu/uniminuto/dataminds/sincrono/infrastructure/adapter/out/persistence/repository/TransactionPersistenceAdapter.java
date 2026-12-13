package co.edu.uniminuto.dataminds.sincrono.infrastructure.adapter.out.persistence.repository;

import co.edu.uniminuto.dataminds.sincrono.domain.model.Transaction;
import co.edu.uniminuto.dataminds.sincrono.domain.model.TransactionStatus;
import co.edu.uniminuto.dataminds.sincrono.domain.port.out.TransactionRepositoryPort;
import co.edu.uniminuto.dataminds.sincrono.infrastructure.adapter.out.persistence.entity.TransactionEntity;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class TransactionPersistenceAdapter implements TransactionRepositoryPort {

    private final SpringDataTransactionRepository jpaRepository;

    public TransactionPersistenceAdapter(SpringDataTransactionRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Transaction save(Transaction transaction) {
        TransactionEntity entity = new TransactionEntity(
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
        return toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<Transaction> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Transaction> findByExternalReference(String externalReference) {
        return jpaRepository.findByExternalReference(externalReference).map(this::toDomain);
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
