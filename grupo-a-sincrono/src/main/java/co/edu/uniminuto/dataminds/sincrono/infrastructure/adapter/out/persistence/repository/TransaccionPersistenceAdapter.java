package co.edu.uniminuto.dataminds.sincrono.infrastructure.adapter.out.persistence.repository;

import co.edu.uniminuto.dataminds.sincrono.domain.model.EstadoTransaccion;
import co.edu.uniminuto.dataminds.sincrono.domain.model.Transaccion;
import co.edu.uniminuto.dataminds.sincrono.domain.port.out.TransaccionRepositoryPort;
import co.edu.uniminuto.dataminds.sincrono.infrastructure.adapter.out.persistence.entity.TransaccionEntity;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class TransaccionPersistenceAdapter implements TransaccionRepositoryPort {

    private final SpringDataTransaccionRepository jpaRepository;

    public TransaccionPersistenceAdapter(SpringDataTransaccionRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Transaccion guardar(Transaccion transaccion) {
        TransaccionEntity entity = new TransaccionEntity(
                transaccion.getId(),
                transaccion.getReferenciaExterna(),
                transaccion.getCuentaOrigen(),
                transaccion.getCuentaDestino(),
                transaccion.getMonto(),
                transaccion.getMoneda(),
                transaccion.getEstado().name(),
                transaccion.getArquitecturaOrigen(),
                transaccion.getFechaCreacion()
        );
        return toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<Transaccion> buscarPorId(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Transaccion> buscarPorReferenciaExterna(String referenciaExterna) {
        return jpaRepository.findByReferenciaExterna(referenciaExterna).map(this::toDomain);
    }

    private Transaccion toDomain(TransaccionEntity entity) {
        return new Transaccion(
                entity.getId(),
                entity.getReferenciaExterna(),
                entity.getCuentaOrigen(),
                entity.getCuentaDestino(),
                entity.getMonto(),
                entity.getMoneda(),
                EstadoTransaccion.valueOf(entity.getEstado()),
                entity.getArquitecturaOrigen(),
                entity.getFechaCreacion()
        );
    }
}
