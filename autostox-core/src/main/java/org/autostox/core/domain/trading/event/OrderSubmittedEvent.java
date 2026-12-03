package org.autostox.core.domain.trading.event;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import org.autostox.core.domain.event.DomainEvent;
import org.autostox.core.domain.trading.Order;

/**
 * The broker accepted an order. It is executed later, see {@link OrderFilledEvent}.
 *
 * @param id unique identifier of the event
 * @param occurredAt time of acceptance
 * @param order the accepted order
 */
public record OrderSubmittedEvent(UUID id, Instant occurredAt, Order order) implements DomainEvent {

    public OrderSubmittedEvent {
        Objects.requireNonNull(id);
        Objects.requireNonNull(occurredAt);
        Objects.requireNonNull(order);
    }
}
