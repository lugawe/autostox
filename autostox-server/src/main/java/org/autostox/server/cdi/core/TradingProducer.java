package org.autostox.server.cdi.core;

import java.time.Clock;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import org.autostox.core.application.trading.DefaultTradingService;
import org.autostox.core.ports.in.trading.TradingService;
import org.autostox.core.ports.out.event.EventPublisher;
import org.autostox.core.ports.out.logging.Logger;
import org.autostox.core.ports.out.trading.Broker;
import org.autostox.server.adapters.out.logging.Slf4jLoggerFactory;

@ApplicationScoped
public class TradingProducer {

    @Inject
    private EventPublisher eventPublisher;

    @Inject
    private Broker broker;

    public TradingProducer() {}

    @Produces
    @Singleton
    public TradingService produceTradingService() {

        Logger logger = Slf4jLoggerFactory.getLogger(DefaultTradingService.class);

        return new DefaultTradingService(Clock.systemUTC(), logger, eventPublisher, broker);
    }
}
