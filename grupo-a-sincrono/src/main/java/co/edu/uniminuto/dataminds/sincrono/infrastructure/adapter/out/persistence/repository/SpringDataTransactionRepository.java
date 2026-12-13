package co.edu.uniminuto.dataminds.sincrono.infrastructure.adapter.out.persistence.repository;

import co.edu.uniminuto.dataminds.sincrono.infrastructure.adapter.out.persistence.entity.TransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataTransactionRepository extends JpaRepository<TransactionEntity, UUID> {
    Optional<TransactionEntity> findByExternalReference(String externalReference);
}
