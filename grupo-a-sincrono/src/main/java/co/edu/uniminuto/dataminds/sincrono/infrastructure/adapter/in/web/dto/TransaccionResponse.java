package co.edu.uniminuto.dataminds.sincrono.infrastructure.adapter.in.web.dto;

import co.edu.uniminuto.dataminds.sincrono.domain.model.Transaccion;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record TransaccionResponse(
        UUID id,
        String referenciaExterna,
        String cuentaOrigen,
        String cuentaDestino,
        BigDecimal monto,
        String moneda,
        String estado,
        String arquitecturaOrigen,
        OffsetDateTime fechaCreacion
) {
    public static TransaccionResponse fromDomain(Transaccion transaccion) {
        return new TransaccionResponse(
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
    }
}
