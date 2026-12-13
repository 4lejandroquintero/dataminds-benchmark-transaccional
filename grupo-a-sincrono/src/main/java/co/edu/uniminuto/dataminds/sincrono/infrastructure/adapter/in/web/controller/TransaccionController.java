package co.edu.uniminuto.dataminds.sincrono.infrastructure.adapter.in.web.controller;

import co.edu.uniminuto.dataminds.sincrono.domain.port.in.TransaccionUseCase;
import co.edu.uniminuto.dataminds.sincrono.infrastructure.adapter.in.web.dto.TransaccionRequest;
import co.edu.uniminuto.dataminds.sincrono.infrastructure.adapter.in.web.dto.TransaccionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transacciones")
@Tag(name = "Transacciones Grupo A (Sincrono)", description = "Ingesta transaccional bloqueante sobre Spring Web MVC y JPA")
public class TransaccionController {

    private final TransaccionUseCase transaccionUseCase;

    public TransaccionController(TransaccionUseCase transaccionUseCase) {
        this.transaccionUseCase = transaccionUseCase;
    }

    @PostMapping
    @Operation(summary = "Registrar una nueva transaccion de forma sincrona")
    public ResponseEntity<TransaccionResponse> registrar(@Valid @RequestBody TransaccionRequest request) {
        var transaccion = transaccionUseCase.registrarTransaccion(
                request.referenciaExterna(),
                request.cuentaOrigen(),
                request.cuentaDestino(),
                request.monto(),
                request.moneda()
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(TransaccionResponse.fromDomain(transaccion));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar el estado de una transaccion por su identificador")
    public ResponseEntity<TransaccionResponse> consultarPorId(@PathVariable UUID id) {
        var transaccion = transaccionUseCase.obtenerPorId(id);
        return ResponseEntity.ok(TransaccionResponse.fromDomain(transaccion));
    }

    @GetMapping("/health")
    @Operation(summary = "Verificar disponibilidad del servicio sincrono")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "servicio", "grupo-a-sincrono",
                "estado", "UP",
                "timestamp", OffsetDateTime.now(ZoneOffset.UTC)
        ));
    }
}
