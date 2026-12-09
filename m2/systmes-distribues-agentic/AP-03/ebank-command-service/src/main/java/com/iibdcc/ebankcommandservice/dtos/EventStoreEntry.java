package com.iibdcc.ebankcommandservice.dtos;

import java.time.Instant;

public record EventStoreEntry(
        String eventId,
        String aggregateId,
        long sequenceNumber,
        Instant timestamp,
        String eventType,
        Object payload
) { }
