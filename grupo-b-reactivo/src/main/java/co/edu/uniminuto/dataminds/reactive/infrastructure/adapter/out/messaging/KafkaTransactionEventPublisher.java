package co.edu.uniminuto.dataminds.reactive.infrastructure.adapter.out.messaging;

import co.edu.uniminuto.dataminds.reactive.domain.model.Transaction;
import co.edu.uniminuto.dataminds.reactive.domain.port.out.TransactionEventPublisherPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class KafkaTransactionEventPublisher implements TransactionEventPublisherPort {

    private static final Logger log = LoggerFactory.getLogger(KafkaTransactionEventPublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String ingestionTopic;
    private final String dltTopic;

    public KafkaTransactionEventPublisher(
            KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${app.kafka.topics.ingestion}") String ingestionTopic,
            @Value("${app.kafka.topics.dlt}") String dltTopic) {
        this.kafkaTemplate = kafkaTemplate;
        this.ingestionTopic = ingestionTopic;
        this.dltTopic = dltTopic;
    }

    @Override
    public Mono<Void> publishProcessedEvent(Transaction transaction) {
        TransactionEventPayload payload = TransactionEventPayload.fromDomain(transaction, null);
        return Mono.fromFuture(() -> kafkaTemplate.send(ingestionTopic, transaction.getExternalReference(), payload))
                .doOnSuccess(res -> log.debug("Evento publicado en {}: {}", ingestionTopic, transaction.getExternalReference()))
                .then();
    }

    @Override
    public Mono<Void> publishToDeadLetterTopic(Transaction transaction, String failureReason) {
        TransactionEventPayload payload = TransactionEventPayload.fromDomain(transaction, failureReason);
        return Mono.fromFuture(() -> kafkaTemplate.send(dltTopic, transaction.getExternalReference(), payload))
                .doOnSuccess(res -> log.warn("Evento enviado a DLT {}: {}", dltTopic, transaction.getExternalReference()))
                .then();
    }
}
