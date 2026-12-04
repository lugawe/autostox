package org.autostox.server.adapters.out.alpaca;

import java.time.Duration;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.infrastructure.Infrastructure;
import io.smallrye.mutiny.operators.multi.processors.BroadcastProcessor;
import markets.alpaca.client.AlpacaClientFactory;
import markets.alpaca.client.AlpacaCredentials;
import markets.alpaca.client.ws.AlpacaStreamReconnectPolicy;
import markets.alpaca.client.ws.TradingEnvironment;
import markets.alpaca.client.ws.TradingStreamListener;
import markets.alpaca.client.ws.TradingSubscription;
import markets.alpaca.client.ws.model.TradeUpdate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AlpacaTradingStream {

    private static final Logger log = LoggerFactory.getLogger(AlpacaTradingStream.class);

    private static final AlpacaStreamReconnectPolicy RECONNECT_POLICY = AlpacaStreamReconnectPolicy.builder()
            .maxAttempts(AlpacaStreamReconnectPolicy.UNLIMITED_ATTEMPTS)
            .build();

    private static final Duration RETRY_INITIAL_BACKOFF = Duration.ofSeconds(1);
    private static final Duration RETRY_MAX_BACKOFF = Duration.ofMinutes(1);

    private static final TradingSubscription NO_STREAMS = new TradingSubscription(Set.of());

    private final AtomicInteger subscribers = new AtomicInteger();

    private final BroadcastProcessor<TradeUpdate> updates = BroadcastProcessor.create();
    private final Multi<TradeUpdate> updateStream;

    private final markets.alpaca.client.ws.AlpacaTradingStream stream;

    public AlpacaTradingStream(AlpacaCredentials credentials, TradingEnvironment environment) {
        this.stream = AlpacaClientFactory.tradingStream(credentials, environment, new Listener(), RECONNECT_POLICY);
        this.updateStream = open();
    }

    public void close() {
        log.info("Alpaca Trading WebSocket: Close");
        stream.close();
    }

    public Multi<TradeUpdate> updates() {
        return updateStream.onOverflow().bufferUnconditionally().emitOn(Infrastructure.getDefaultWorkerPool());
    }

    private Multi<TradeUpdate> open() {
        return Multi.createFrom()
                .deferred(() -> {
                    subscribe();
                    return updates.onFailure()
                            .invoke(e -> log.error("Alpaca Trading WebSocket: Update stream failed, resubscribing", e))
                            .onFailure()
                            .retry()
                            .withBackOff(RETRY_INITIAL_BACKOFF, RETRY_MAX_BACKOFF)
                            .indefinitely();
                })
                .onTermination()
                .invoke(this::unsubscribe)
                .broadcast()
                .withCancellationAfterLastSubscriberDeparture()
                .toAllSubscribers();
    }

    private synchronized void subscribe() {
        if (subscribers.incrementAndGet() == 1) {
            log.info("Alpaca Trading WebSocket: Subscribe updates");
            stream.listen(subscription());
            stream.connect();
        }
    }

    private synchronized void unsubscribe() {
        if (subscribers.decrementAndGet() == 0 && !stream.isClosed()) {
            log.info("Alpaca Trading WebSocket: Unsubscribe updates");
            stream.listen(NO_STREAMS);
        }
    }

    private TradingSubscription subscription() {
        return TradingSubscription.TRADE_UPDATES;
    }

    private class Listener implements TradingStreamListener {

        private Listener() {}

        @Override
        public void onTradeUpdate(TradeUpdate update) {
            log.debug(
                    "Alpaca Trading WebSocket: Update {} for {}",
                    update.event(),
                    update.order().symbol());
            updates.onNext(update);
        }

        @Override
        public void onDisconnected(int code, String reason, boolean willReconnect) {
            if (willReconnect) {
                log.warn("Alpaca Trading WebSocket: Disconnected {} {}", code, reason);
            } else {
                log.error("Alpaca Trading WebSocket: Disconnected {} {}, no reconnect", code, reason);
            }
        }

        @Override
        public void onReconnecting(int attempt) {
            log.warn("Alpaca Trading WebSocket: Reconnecting (attempt {})", attempt);
        }

        @Override
        public void onReconnected() {
            log.info("Alpaca Trading WebSocket: Reconnected");
        }

        @Override
        public void onError(String message) {
            log.error("Alpaca Trading WebSocket: Error {}", message);
        }
    }
}
