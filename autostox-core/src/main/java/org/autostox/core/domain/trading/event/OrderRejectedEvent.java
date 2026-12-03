package org.autostox.core.domain.trading.event;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import org.autostox.core.domain.event.DomainEvent;
import org.autostox.core.domain.trading.Order;

/**
 * The broker refused an order, e.g. because of insufficient buying power or an unknown symbol.
 *
 * @param id unique identifier of the event
 * @param occurredAt time of rejection
 * @param order the rejected order
 * @param reason why the order was rejected
 */
public record OrderRejectedEvent(UUID id, Instant occurredAt, Order order, String reason) implements DomainEvent {

    public OrderRejectedEvent {
        Objects.requireNonNull(id);
        Objects.requireNonNull(occurredAt);
        Objects.requireNonNull(order);
        Objects.requireNonNull(reason);
    }
}
