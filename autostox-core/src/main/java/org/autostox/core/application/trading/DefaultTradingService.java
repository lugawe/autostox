package org.autostox.core.application.trading;

import java.time.Clock;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.Flow;

import org.autostox.core.domain.exception.OrderRejectedException;
import org.autostox.core.domain.trading.Fill;
import org.autostox.core.domain.trading.Order;
import org.autostox.core.domain.trading.account.Account;
import org.autostox.core.domain.trading.event.AccountRetrievedEvent;
import org.autostox.core.domain.trading.event.FillStreamEndedEvent;
import org.autostox.core.domain.trading.event.FillStreamItemEvent;
import org.autostox.core.domain.trading.event.FillStreamStartedEvent;
import org.autostox.core.domain.trading.event.OrderRejectedEvent;
import org.autostox.core.domain.trading.event.OrderSubmittedEvent;
import org.autostox.core.ports.in.trading.TradingService;
import org.autostox.core.ports.out.event.EventPublisher;
import org.autostox.core.ports.out.logging.Logger;
import org.autostox.core.ports.out.trading.Broker;
import org.autostox.core.util.publisher.PublisherListener;
import org.autostox.core.util.publisher.Publishers;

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

        Account account = broker.getAccount();

        eventPublisher.publish(new AccountRetrievedEvent(UUID.randomUUID(), clock.instant(), account));

        return account;
    }

    @Override
    public void submitOrder(Order order) {

        logger.debug("submitOrder {}", order);

        try {
            broker.submitOrder(order);
        } catch (OrderRejectedException e) {
            eventPublisher.publish(new OrderRejectedEvent(UUID.randomUUID(), clock.instant(), order, e.reason()));
            throw e;
        }

        eventPublisher.publish(new OrderSubmittedEvent(UUID.randomUUID(), clock.instant(), order));
    }

    @Override
    public Flow.Publisher<Fill> fills() {

        logger.debug("fills");

        Flow.Publisher<Fill> publisher = broker.fills();
        return Publishers.tap(publisher, new PublisherListener<>() {

            @Override
            public void onStart() {
                eventPublisher.publish(new FillStreamStartedEvent(UUID.randomUUID(), clock.instant()));
            }

            @Override
            public void onItem(Fill fill) {
                eventPublisher.publish(new FillStreamItemEvent(UUID.randomUUID(), clock.instant(), fill));
            }

            @Override
            public void onEnd(Throwable error) {
                eventPublisher.publish(new FillStreamEndedEvent(UUID.randomUUID(), clock.instant(), error));
            }
        });
    }

    private void watchFills() {
        broker.fills().subscribe(new FillEventSubscriber(clock, logger, eventPublisher));
    }
}
