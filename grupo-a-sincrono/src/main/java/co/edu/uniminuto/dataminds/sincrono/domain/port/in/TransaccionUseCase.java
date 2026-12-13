package co.edu.uniminuto.dataminds.sincrono.domain.port.in;

import co.edu.uniminuto.dataminds.sincrono.domain.model.Transaccion;
import java.math.BigDecimal;
import java.util.UUID;

public interface TransaccionUseCase {
    Transaccion registrarTransaccion(String referenciaExterna,
                                     String cuentaOrigen,
                                     String cuentaDestino,
                                     BigDecimal monto,
                                     String moneda);

    Transaccion obtenerPorId(UUID id);
}
