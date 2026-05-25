package com.example.transaction_service.generator;

import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.id.IdentifierGenerator;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

public class CustomIdGenerator implements IdentifierGenerator {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("ddMMyyHHmmss");

    private static final AtomicLong SEQUENCE = new AtomicLong(1);

    @Override
    public Serializable generate(SharedSessionContractImplementor session, Object object) {

        String timestampStr = LocalDateTime.now().format(FORMATTER);

        long nextSeq = SEQUENCE.getAndIncrement() % 100000;
        String uniqueNumberStr = String.format("%05d", nextSeq);

        String combinedIdStr = timestampStr + uniqueNumberStr;

        return Long.parseLong(combinedIdStr);
    }
}