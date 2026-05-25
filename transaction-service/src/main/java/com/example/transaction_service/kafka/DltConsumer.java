package com.example.transaction_service.kafka;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class DltConsumer {

    @KafkaListener(
            topics = "${app.kafka.topic}.DLT",
            groupId = "${spring.kafka.consumer.group-id}-dlt-group"
    )
    public void consumeDeadLetterEvent(ConsumerRecord<String, String> record) {
        log.error("================================================================");
        log.error("ALERT: POISON PILL SHIFTED TO DEAD LETTER TOPIC (DLT)");
        log.error("From Original Partition: {}, At DLT Offset: {}", record.partition(), record.offset());
        log.error("Failed Transaction Key (ID): {}", record.key());
        log.error("Failed Transaction Payload: {}", record.value());

        org.apache.kafka.common.header.Header exceptionHeader = record.headers().lastHeader("kafka_dlt-exception-message");
        if (exceptionHeader != null) {
            log.error("Reason for Failure: {}", new String(exceptionHeader.value()));
        }
        log.error("Action Plan: Logging event to disk for manual engineer reconciliation.");
        log.error("================================================================");
    }
}