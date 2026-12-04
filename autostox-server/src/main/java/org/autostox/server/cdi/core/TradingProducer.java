package org.autostox.server.cdi.core;

import java.time.Clock;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import org.autostox.core.application.trading.DefaultTradingService;
import org.autostox.core.application.trading.FillEventSubscriber;
import org.autostox.core.ports.in.trading.TradingService;
import org.autostox.core.ports.out.event.EventPublisher;
import org.autostox.core.ports.out.logging.Logger;
import org.autostox.core.ports.out.trading.Broker;
import org.autostox.server.adapters.out.logging.Slf4jLoggerFactory;

import io.quarkus.runtime.StartupEvent;

@ApplicationScoped
public class TradingProducer {

    @Inject
    private EventPublisher eventPublisher;

    @Inject
    private Broker broker;

    public TradingProducer() {}

    protected void watchFills(@Observes StartupEvent e, TradingService tradingService) {

        Logger logger = Slf4jLoggerFactory.getLogger(DefaultTradingService.class);

        tradingService.fills().subscribe(new FillEventSubscriber(Clock.systemUTC(), logger, eventPublisher));
    }

    @Produces
    @Singleton
    public TradingService produceTradingService() {

        Logger logger = Slf4jLoggerFactory.getLogger(DefaultTradingService.class);

        return new DefaultTradingService(Clock.systemUTC(), logger, eventPublisher, broker);
    }
}
