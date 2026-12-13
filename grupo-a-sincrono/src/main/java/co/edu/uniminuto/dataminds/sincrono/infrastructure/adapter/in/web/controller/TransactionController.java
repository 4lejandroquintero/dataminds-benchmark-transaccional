package co.edu.uniminuto.dataminds.sincrono.infrastructure.adapter.in.web.controller;

import co.edu.uniminuto.dataminds.sincrono.domain.port.in.TransactionUseCase;
import co.edu.uniminuto.dataminds.sincrono.infrastructure.adapter.in.web.dto.TransactionRequest;
import co.edu.uniminuto.dataminds.sincrono.infrastructure.adapter.in.web.dto.TransactionResponse;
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
@RequestMapping("/api/v1/transactions")
@Tag(name = "Transactions Group A (Synchronous)", description = "Blocking transactional ingestion on Spring Web MVC and JPA")
public class TransactionController {

    private final TransactionUseCase transactionUseCase;

    public TransactionController(TransactionUseCase transactionUseCase) {
        this.transactionUseCase = transactionUseCase;
    }

    @PostMapping
    @Operation(summary = "Register a new transaction synchronously")
    public ResponseEntity<TransactionResponse> register(@Valid @RequestBody TransactionRequest request) {
        var transaction = transactionUseCase.registerTransaction(
                request.externalReference(),
                request.sourceAccount(),
                request.targetAccount(),
                request.amount(),
                request.currency()
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(TransactionResponse.fromDomain(transaction));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get transaction status by identifier")
    public ResponseEntity<TransactionResponse> getById(@PathVariable UUID id) {
        var transaction = transactionUseCase.getById(id);
        return ResponseEntity.ok(TransactionResponse.fromDomain(transaction));
    }

    @GetMapping("/health")
    @Operation(summary = "Verify availability of the synchronous service")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "service", "grupo-a-sincrono",
                "status", "UP",
                "timestamp", OffsetDateTime.now(ZoneOffset.UTC)
        ));
    }
}
