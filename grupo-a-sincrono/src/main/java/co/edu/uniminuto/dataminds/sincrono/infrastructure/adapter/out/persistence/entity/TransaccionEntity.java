package co.edu.uniminuto.dataminds.sincrono.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "transacciones")
public class TransaccionEntity {

    @Id
    private UUID id;

    @Column(name = "referencia_externa", nullable = false, unique = true, length = 64)
    private String referenciaExterna;

    @Column(name = "cuenta_origen", nullable = false, length = 32)
    private String cuentaOrigen;

    @Column(name = "cuenta_destino", nullable = false, length = 32)
    private String cuentaDestino;

    @Column(name = "monto", nullable = false, precision = 15, scale = 2)
    private BigDecimal monto;

    @Column(name = "moneda", nullable = false, length = 3)
    private String moneda;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado;

    @Column(name = "arquitectura_origen", nullable = false, length = 20)
    private String arquitecturaOrigen;

    @Column(name = "fecha_creacion", nullable = false)
    private OffsetDateTime fechaCreacion;

    public TransaccionEntity() {
    }

    public TransaccionEntity(UUID id,
                             String referenciaExterna,
                             String cuentaOrigen,
                             String cuentaDestino,
                             BigDecimal monto,
                             String moneda,
                             String estado,
                             String arquitecturaOrigen,
                             OffsetDateTime fechaCreacion) {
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

    public UUID getId() { return id; }
    public String getReferenciaExterna() { return referenciaExterna; }
    public String getCuentaOrigen() { return cuentaOrigen; }
    public String getCuentaDestino() { return cuentaDestino; }
    public BigDecimal getMonto() { return monto; }
    public String getMoneda() { return moneda; }
    public String getEstado() { return estado; }
    public String getArquitecturaOrigen() { return arquitecturaOrigen; }
    public OffsetDateTime getFechaCreacion() { return fechaCreacion; }
}
