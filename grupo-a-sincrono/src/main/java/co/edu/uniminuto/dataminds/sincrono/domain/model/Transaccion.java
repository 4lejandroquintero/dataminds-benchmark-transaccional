package co.edu.uniminuto.dataminds.sincrono.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

public class Transaccion {

    private final UUID id;
    private final String referenciaExterna;
    private final String cuentaOrigen;
    private final String cuentaDestino;
    private final BigDecimal monto;
    private final String moneda;
    private final EstadoTransaccion estado;
    private final String arquitecturaOrigen;
    private final OffsetDateTime fechaCreacion;

    public Transaccion(UUID id,
                       String referenciaExterna,
                       String cuentaOrigen,
                       String cuentaDestino,
                       BigDecimal monto,
                       String moneda,
                       EstadoTransaccion estado,
                       String arquitecturaOrigen,
                       OffsetDateTime fechaCreacion) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto de la transaccion debe ser mayor a cero");
        }
        if (cuentaOrigen != null && cuentaOrigen.equals(cuentaDestino)) {
            throw new IllegalArgumentException("La cuenta origen y destino no pueden ser iguales");
        }
        this.id = id;
        this.referenciaExterna = referenciaExterna;
        this.cuentaOrigen = cuentaOrigen;
        this.cuentaDestino = cuentaDestino;
        this.monto = monto;
        this.moneda = moneda;
        this.estado = estado;
        this.arquitecturaOrigen = arquitecturaOrigen;
        this.fechaCreacion = fechaCreacion;
    }

    public static Transaccion crearNueva(String referenciaExterna,
                                         String cuentaOrigen,
                                         String cuentaDestino,
                                         BigDecimal monto,
                                         String moneda) {
        return new Transaccion(
                UUID.randomUUID(),
                referenciaExterna,
                cuentaOrigen,
                cuentaDestino,
                monto,
                moneda.toUpperCase(),
                EstadoTransaccion.PROCESADA,
                "GRUPO_A_SINC",
                OffsetDateTime.now(ZoneOffset.UTC)
        );
    }

    public UUID getId() { return id; }
    public String getReferenciaExterna() { return referenciaExterna; }
    public String getCuentaOrigen() { return cuentaOrigen; }
    public String getCuentaDestino() { return cuentaDestino; }
    public BigDecimal getMonto() { return monto; }
    public String getMoneda() { return moneda; }
    public EstadoTransaccion getEstado() { return estado; }
    public String getArquitecturaOrigen() { return arquitecturaOrigen; }
    public OffsetDateTime getFechaCreacion() { return fechaCreacion; }
}
