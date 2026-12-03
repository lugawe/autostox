package org.autostox.core.domain.trading.event;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import org.autostox.core.domain.event.DomainEvent;
import org.autostox.core.domain.trading.Fill;

/**
 * A fill was emitted to a fill stream subscriber.
 *
 * @param id unique identifier of the event
 * @param occurredAt time of emission
 * @param fill the emitted fill
 */
public record FillStreamItemEvent(UUID id, Instant occurredAt, Fill fill) implements DomainEvent {

    public FillStreamItemEvent {
        Objects.requireNonNull(id);
        Objects.requireNonNull(occurredAt);
        Objects.requireNonNull(fill);
    }
}
