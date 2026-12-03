package org.autostox.core.domain.trading.event;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import org.autostox.core.domain.event.DomainEvent;

/**
 * A subscriber started streaming fills.
 *
 * @param id unique identifier of the event
 * @param occurredAt time of subscription
 */
public record FillStreamStartedEvent(UUID id, Instant occurredAt) implements DomainEvent {

    public FillStreamStartedEvent {
        Objects.requireNonNull(id);
        Objects.requireNonNull(occurredAt);
    }
}
