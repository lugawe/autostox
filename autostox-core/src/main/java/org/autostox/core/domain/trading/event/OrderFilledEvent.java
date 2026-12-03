package org.autostox.core.domain.trading.event;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import org.autostox.core.domain.event.DomainEvent;
import org.autostox.core.domain.trading.Fill;

/**
 * An order was executed, completely or partially. A partially executed order leads to several events.
 *
 * @param id unique identifier of the event
 * @param occurredAt time at which the execution was reported
 * @param fill the execution
 */
public record OrderFilledEvent(UUID id, Instant occurredAt, Fill fill) implements DomainEvent {

    public OrderFilledEvent {
        Objects.requireNonNull(id);
        Objects.requireNonNull(occurredAt);
        Objects.requireNonNull(fill);
    }
}
