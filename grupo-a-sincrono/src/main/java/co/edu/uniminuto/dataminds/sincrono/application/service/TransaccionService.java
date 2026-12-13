package co.edu.uniminuto.dataminds.sincrono.application.service;

import co.edu.uniminuto.dataminds.sincrono.domain.exception.TransaccionNoEncontradaException;
import co.edu.uniminuto.dataminds.sincrono.domain.model.Transaccion;
import co.edu.uniminuto.dataminds.sincrono.domain.port.in.TransaccionUseCase;
import co.edu.uniminuto.dataminds.sincrono.domain.port.out.TransaccionRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class TransaccionService implements TransaccionUseCase {

    private final TransaccionRepositoryPort repositoryPort;

    public TransaccionService(TransaccionRepositoryPort repositoryPort) {
        this.repositoryPort = repositoryPort;
    }

    @Override
    @Transactional
    public Transaccion registrarTransaccion(String referenciaExterna,
                                            String cuentaOrigen,
                                            String cuentaDestino,
                                            BigDecimal monto,
                                            String moneda) {
        return repositoryPort.buscarPorReferenciaExterna(referenciaExterna)
                .orElseGet(() -> {
                    Transaccion nueva = Transaccion.crearNueva(
                            referenciaExterna,
                            cuentaOrigen,
                            cuentaDestino,
                            monto,
                            moneda
                    );
                    return repositoryPort.guardar(nueva);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public Transaccion obtenerPorId(UUID id) {
        return repositoryPort.buscarPorId(id)
                .orElseThrow(() -> new TransaccionNoEncontradaException(id));
    }
}
