package org.autostox.server.adapters.out.alpaca;

import java.time.Duration;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.operators.multi.processors.BroadcastProcessor;
import markets.alpaca.client.AlpacaClientFactory;
import markets.alpaca.client.AlpacaCredentials;
import markets.alpaca.client.ws.AlpacaStreamReconnectPolicy;
import markets.alpaca.client.ws.AlpacaTradingStream;
import markets.alpaca.client.ws.TradingEnvironment;
import markets.alpaca.client.ws.TradingStreamListener;
import markets.alpaca.client.ws.TradingSubscription;
import markets.alpaca.client.ws.model.TradeUpdate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AlpacaTradeStream {

    private static final Logger log = LoggerFactory.getLogger(AlpacaTradeStream.class);

    private static final AlpacaStreamReconnectPolicy RECONNECT_POLICY = AlpacaStreamReconnectPolicy.builder()
            .maxAttempts(AlpacaStreamReconnectPolicy.UNLIMITED_ATTEMPTS)
            .build();

    private static final Duration RETRY_INITIAL_BACKOFF = Duration.ofSeconds(1);
    private static final Duration RETRY_MAX_BACKOFF = Duration.ofMinutes(1);

    private static final int SUBSCRIBER_BUFFER_SIZE = 1024;

    private final BroadcastProcessor<TradeUpdate> updates = BroadcastProcessor.create();
    private final AtomicInteger connections = new AtomicInteger();

    private final AlpacaTradingStream stream;
    private final Multi<TradeUpdate> updateStream;

    public AlpacaTradeStream(AlpacaCredentials credentials, TradingEnvironment environment) {
        this.stream = AlpacaClientFactory.tradingStream(credentials, environment, new Listener(), RECONNECT_POLICY);
        this.updateStream = open();
    }

    public void disconnect() {
        log.info("Alpaca Trading WebSocket: Disconnect");
        stream.close();
    }

    public Multi<TradeUpdate> updates() {
        return updateStream.onOverflow().buffer(SUBSCRIBER_BUFFER_SIZE);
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

    private void subscribe() {
        if (connections.incrementAndGet() == 1) {
            log.info("Alpaca Trading WebSocket: Subscribe trade updates");
            stream.listen(subscription());
            stream.connect();
        }
    }

    private void unsubscribe() {
        if (connections.decrementAndGet() == 0 && !stream.isClosed()) {
            log.info("Alpaca Trading WebSocket: Unsubscribe trade updates");
            stream.listen(new TradingSubscription(Set.of()));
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
                    "Alpaca Trading WebSocket: {} for {}",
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
