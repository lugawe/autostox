package org.autostox.core.domain.trading.event;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import org.autostox.core.domain.event.DomainEvent;
import org.autostox.core.domain.trading.account.Account;

/**
 * The trading account was retrieved.
 *
 * @param id unique identifier of the event
 * @param occurredAt time of retrieval
 * @param account the retrieved account
 */
public record AccountRetrievedEvent(UUID id, Instant occurredAt, Account account) implements DomainEvent {

    public AccountRetrievedEvent {
        Objects.requireNonNull(id);
        Objects.requireNonNull(occurredAt);
        Objects.requireNonNull(account);
    }
}
