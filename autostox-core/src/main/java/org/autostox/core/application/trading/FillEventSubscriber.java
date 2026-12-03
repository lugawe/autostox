package org.autostox.core.application.trading;

import java.time.Clock;
import java.util.UUID;
import java.util.concurrent.Flow;

import org.autostox.core.domain.trading.Fill;
import org.autostox.core.domain.trading.event.OrderFilledEvent;
import org.autostox.core.ports.out.event.EventPublisher;
import org.autostox.core.ports.out.logging.Logger;

public final class FillEventSubscriber implements Flow.Subscriber<Fill> {

    private final Clock clock;
    private final Logger logger;
    private final EventPublisher eventPublisher;

    public FillEventSubscriber(Clock clock, Logger logger, EventPublisher eventPublisher) {
        this.clock = clock;
        this.logger = logger;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public void onSubscribe(Flow.Subscription subscription) {
        subscription.request(Long.MAX_VALUE);
    }

    @Override
    public void onNext(Fill fill) {
        eventPublisher.publish(new OrderFilledEvent(UUID.randomUUID(), clock.instant(), fill));
    }

    @Override
    public void onError(Throwable error) {
        logger.error("Fill stream failed", error);
    }

    @Override
    public void onComplete() {
        logger.warn("Fill stream completed");
    }
}
