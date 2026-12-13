package co.edu.uniminuto.dataminds.sincrono.infrastructure.adapter.out.persistence.repository;

import co.edu.uniminuto.dataminds.sincrono.infrastructure.adapter.out.persistence.entity.TransaccionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataTransaccionRepository extends JpaRepository<TransaccionEntity, UUID> {
    Optional<TransaccionEntity> findByReferenciaExterna(String referenciaExterna);
}
