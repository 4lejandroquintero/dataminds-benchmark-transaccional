package co.edu.uniminuto.dataminds.reactive.infrastructure.adapter.in.messaging;

import co.edu.uniminuto.dataminds.reactive.infrastructure.adapter.out.messaging.TransactionEventPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class KafkaTransactionConsumer {

    private static final Logger log = LoggerFactory.getLogger(KafkaTransactionConsumer.class);

    @KafkaListener(topics = "${app.kafka.topics.ingestion}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeProcessedTransaction(TransactionEventPayload payload) {
        log.debug("Transaccion procesada recibida desde Kafka: ref={}, estado={}",
                payload.externalReference(), payload.status());
    }

    @KafkaListener(topics = "${app.kafka.topics.dlt}", groupId = "${spring.kafka.consumer.group-id}-dlt")
    public void consumeDeadLetterTransaction(TransactionEventPayload payload) {
        log.warn("Mensaje recibido en DLT para reproceso: ref={}, motivo={}",
                payload.externalReference(), payload.failureReason());
    }
}
