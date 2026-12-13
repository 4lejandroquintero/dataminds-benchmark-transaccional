package co.edu.uniminuto.dataminds.sincrono.domain.port.out;

import co.edu.uniminuto.dataminds.sincrono.domain.model.Transaccion;
import java.util.Optional;
import java.util.UUID;

public interface TransaccionRepositoryPort {
    Transaccion guardar(Transaccion transaccion);
    Optional<Transaccion> buscarPorId(UUID id);
    Optional<Transaccion> buscarPorReferenciaExterna(String referenciaExterna);
}
