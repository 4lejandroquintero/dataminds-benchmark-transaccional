package co.edu.uniminuto.dataminds.reactive.infrastructure.adapter.in.web.controller;

import co.edu.uniminuto.dataminds.reactive.domain.model.TransactionStatus;
import co.edu.uniminuto.dataminds.reactive.domain.port.in.TransactionUseCase;
import co.edu.uniminuto.dataminds.reactive.infrastructure.adapter.in.web.dto.TransactionRequest;
import co.edu.uniminuto.dataminds.reactive.infrastructure.adapter.in.web.dto.TransactionResponse;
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
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transactions")
@Tag(name = "Transactions Group B (Reactive)", description = "Non-blocking transactional ingestion on WebFlux, R2DBC and Kafka")
public class TransactionController {

    private final TransactionUseCase transactionUseCase;

    public TransactionController(TransactionUseCase transactionUseCase) {
        this.transactionUseCase = transactionUseCase;
    }

    @PostMapping
    @Operation(summary = "Register a new transaction asynchronously")
    public Mono<ResponseEntity<TransactionResponse>> register(@Valid @RequestBody TransactionRequest request) {
        return transactionUseCase.registerTransaction(
                        request.externalReference(),
                        request.sourceAccount(),
                        request.targetAccount(),
                        request.amount(),
                        request.currency()
                )
                .map(tx -> {
                    HttpStatus status = tx.getStatus() == TransactionStatus.QUEUED
                            ? HttpStatus.ACCEPTED
                            : HttpStatus.CREATED;
                    return ResponseEntity.status(status).body(TransactionResponse.fromDomain(tx));
                });
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get transaction status by identifier")
    public Mono<ResponseEntity<TransactionResponse>> getById(@PathVariable UUID id) {
        return transactionUseCase.getById(id)
                .map(tx -> ResponseEntity.ok(TransactionResponse.fromDomain(tx)));
    }

    @GetMapping("/health")
    @Operation(summary = "Verify availability of the reactive service")
    public Mono<ResponseEntity<Map<String, Object>>> health() {
        return Mono.just(ResponseEntity.ok(Map.of(
                "service", "grupo-b-reactivo",
                "status", "UP",
                "timestamp", OffsetDateTime.now(ZoneOffset.UTC)
        )));
    }
}
