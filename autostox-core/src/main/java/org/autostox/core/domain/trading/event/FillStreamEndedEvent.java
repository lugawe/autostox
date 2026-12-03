package org.autostox.core.domain.trading.event;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import org.autostox.core.domain.event.DomainEvent;

/**
 * A fill stream ended, either regularly or with an error.
 *
 * @param id unique identifier of the event
 * @param occurredAt time at which the stream ended
 * @param error the error that terminated the stream, or {@code null} if it completed regularly
 */
public record FillStreamEndedEvent(UUID id, Instant occurredAt, Throwable error) implements DomainEvent {

    public FillStreamEndedEvent {
        Objects.requireNonNull(id);
        Objects.requireNonNull(occurredAt);
    }

    public boolean failed() {
        return error != null;
    }
}
