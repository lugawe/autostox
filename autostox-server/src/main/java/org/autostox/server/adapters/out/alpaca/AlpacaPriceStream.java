package org.autostox.server.adapters.out.alpaca;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.autostox.core.domain.instrument.Symbol;

import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.operators.multi.processors.BroadcastProcessor;
import markets.alpaca.client.AlpacaClientFactory;
import markets.alpaca.client.AlpacaCredentials;
import markets.alpaca.client.ws.AlpacaStockStream;
import markets.alpaca.client.ws.AlpacaStreamEnvironment;
import markets.alpaca.client.ws.AlpacaStreamReconnectPolicy;
import markets.alpaca.client.ws.StockSource;
import markets.alpaca.client.ws.StockStreamListener;
import markets.alpaca.client.ws.StockSubscription;
import markets.alpaca.client.ws.model.StockTrade;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AlpacaPriceStream {

    private static final Logger log = LoggerFactory.getLogger(AlpacaPriceStream.class);

    private static final AlpacaStreamReconnectPolicy RECONNECT_POLICY = AlpacaStreamReconnectPolicy.builder()
            .maxAttempts(AlpacaStreamReconnectPolicy.UNLIMITED_ATTEMPTS)
            .build();

    private static final Duration RETRY_INITIAL_BACKOFF = Duration.ofSeconds(1);
    private static final Duration RETRY_MAX_BACKOFF = Duration.ofMinutes(1);

    private final BroadcastProcessor<StockTrade> trades = BroadcastProcessor.create();
    private final Map<Symbol, Multi<StockTrade>> tradeStreams = new ConcurrentHashMap<>();
    private final Map<Symbol, Integer> connections = new ConcurrentHashMap<>();

    private final AlpacaStockStream stream;

    public AlpacaPriceStream(AlpacaCredentials credentials, StockSource source) {
        this.stream = AlpacaClientFactory.stockStream(
                credentials, source, AlpacaStreamEnvironment.PRODUCTION, new Listener(), RECONNECT_POLICY);
    }

    public void disconnect() {
        log.info("Alpaca Price WebSocket: Disconnect");
        stream.close();
    }

    public Multi<StockTrade> trades(Symbol symbol) {
        return tradeStreams.computeIfAbsent(symbol, this::open).onOverflow().dropPreviousItems();
    }

    private Multi<StockTrade> open(Symbol symbol) {
        return Multi.createFrom()
                .deferred(() -> {
                    subscribe(symbol);
                    return trades.filter(trade -> symbol.value().equals(trade.symbol()))
                            .onFailure()
                            .invoke(e -> log.error(
                                    "Alpaca Price WebSocket: Trade stream for {} failed, resubscribing", symbol, e))
                            .onFailure()
                            .retry()
                            .withBackOff(RETRY_INITIAL_BACKOFF, RETRY_MAX_BACKOFF)
                            .indefinitely();
                })
                .onTermination()
                .invoke(() -> unsubscribe(symbol))
                .broadcast()
                .withCancellationAfterLastSubscriberDeparture()
                .toAllSubscribers();
    }

    private void subscribe(Symbol symbol) {
        if (connections.merge(symbol, 1, Integer::sum) == 1) {
            log.info("Alpaca Price WebSocket: Subscribe trades for {}", symbol);
            stream.subscribe(subscription(symbol));
            stream.connect();
        }
    }

    private void unsubscribe(Symbol symbol) {
        if (connections.computeIfPresent(symbol, (_, n) -> n > 1 ? n - 1 : null) == null && !stream.isClosed()) {
            log.info("Alpaca Price WebSocket: Unsubscribe trades for {}", symbol);
            stream.unsubscribe(subscription(symbol));
        }
    }

    private StockSubscription subscription(Symbol symbol) {
        return StockSubscription.builder().trades(symbol.value()).build();
    }

    private class Listener implements StockStreamListener {

        private Listener() {}

        @Override
        public void onTrade(StockTrade trade) {
            log.debug("Alpaca Price WebSocket: Trade for {}", trade.symbol());
            trades.onNext(trade);
        }

        @Override
        public void onDisconnected(int code, String reason, boolean willReconnect) {
            if (willReconnect) {
                log.warn("Alpaca Price WebSocket: Disconnected {} {}", code, reason);
            } else {
                log.error("Alpaca Price WebSocket: Disconnected {} {}, no reconnect", code, reason);
            }
        }

        @Override
        public void onReconnecting(int attempt) {
            log.warn("Alpaca Price WebSocket: Reconnecting (attempt {})", attempt);
        }

        @Override
        public void onReconnected() {
            log.info("Alpaca Price WebSocket: Reconnected");
        }

        @Override
        public void onError(int code, String message) {
            log.error("Alpaca Price WebSocket: Error {} {}", code, message);
        }
    }
}
