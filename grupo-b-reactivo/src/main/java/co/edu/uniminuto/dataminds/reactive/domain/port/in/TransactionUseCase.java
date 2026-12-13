package co.edu.uniminuto.dataminds.reactive.domain.port.in;

import co.edu.uniminuto.dataminds.reactive.domain.model.Transaction;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.UUID;

public interface TransactionUseCase {
    Mono<Transaction> registerTransaction(String externalReference,
                                          String sourceAccount,
                                          String targetAccount,
                                          BigDecimal amount,
                                          String currency);

    Mono<Transaction> getById(UUID id);
}
