package co.edu.uniminuto.dataminds.reactive.domain.port.out;

import co.edu.uniminuto.dataminds.reactive.domain.model.Transaction;
import reactor.core.publisher.Mono;

public interface TransactionEventPublisherPort {
    Mono<Void> publishProcessedEvent(Transaction transaction);
    Mono<Void> publishToDeadLetterTopic(Transaction transaction, String failureReason);
}
