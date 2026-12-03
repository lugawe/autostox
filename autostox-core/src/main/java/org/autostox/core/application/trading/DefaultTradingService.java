package org.autostox.core.application.trading;

import java.time.Clock;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.Flow;

import org.autostox.core.domain.account.Account;
import org.autostox.core.domain.exception.OrderRejectedException;
import org.autostox.core.domain.trading.Fill;
import org.autostox.core.domain.trading.Order;
import org.autostox.core.domain.trading.event.OrderRejectedEvent;
import org.autostox.core.domain.trading.event.OrderSubmittedEvent;
import org.autostox.core.ports.in.trading.TradingService;
import org.autostox.core.ports.out.event.EventPublisher;
import org.autostox.core.ports.out.logging.Logger;
import org.autostox.core.ports.out.trading.Broker;

public final class DefaultTradingService implements TradingService {

    private final Clock clock;
    private final Logger logger;
    private final EventPublisher eventPublisher;
    private final Broker broker;

    public DefaultTradingService(Clock clock, Logger logger, EventPublisher eventPublisher, Broker broker) {
        this.clock = Objects.requireNonNull(clock);
        this.logger = Objects.requireNonNull(logger);
        this.eventPublisher = Objects.requireNonNull(eventPublisher);
        this.broker = Objects.requireNonNull(broker);
        this.watchFills();
    }

    @Override
    public Account getAccount() {

        logger.debug("getAccount");

        return broker.getAccount();
    }

    @Override
    public Flow.Publisher<Fill> fills() {

        logger.debug("fills");

        return broker.fills();
    }

    @Override
    public void submitOrder(Order order) {

        logger.debug("submitOrder {}", order);

        try {
            broker.submitOrder(order);
        } catch (OrderRejectedException e) {
            eventPublisher.publish(new OrderRejectedEvent(UUID.randomUUID(), clock.instant(), order, e.getMessage()));
            throw e;
        }

        eventPublisher.publish(new OrderSubmittedEvent(UUID.randomUUID(), clock.instant(), order));
    }

    private void watchFills() {
        broker.fills().subscribe(new FillEventSubscriber(clock, logger, eventPublisher));
    }
}
