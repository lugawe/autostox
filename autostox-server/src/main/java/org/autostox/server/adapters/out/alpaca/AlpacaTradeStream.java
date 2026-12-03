package org.autostox.server.adapters.out.alpaca;

import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.operators.multi.processors.BroadcastProcessor;
import markets.alpaca.client.AlpacaClientFactory;
import markets.alpaca.client.AlpacaCredentials;
import markets.alpaca.client.ws.AlpacaTradingStream;
import markets.alpaca.client.ws.TradingEnvironment;
import markets.alpaca.client.ws.TradingStreamListener;
import markets.alpaca.client.ws.TradingSubscription;
import markets.alpaca.client.ws.model.TradeUpdate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AlpacaTradeStream {

    private static final Logger log = LoggerFactory.getLogger(AlpacaTradeStream.class);

    private final BroadcastProcessor<TradeUpdate> updates = BroadcastProcessor.create();
    private final AtomicInteger connections = new AtomicInteger();

    private final AlpacaTradingStream stream;
    private final Multi<TradeUpdate> updateStream;

    public AlpacaTradeStream(AlpacaCredentials credentials, TradingEnvironment environment) {
        this.stream = AlpacaClientFactory.tradingStream(credentials, environment, new Listener());
        this.updateStream = open();
    }

    public void disconnect() {
        log.info("Alpaca Trading WebSocket: Disconnect");
        stream.close();
    }

    public Multi<TradeUpdate> updates() {
        return updateStream;
    }

    private Multi<TradeUpdate> open() {
        // Unlike prices, no update may be dropped, since it may carry a fill.
        return Multi.createFrom()
                .deferred(() -> {
                    subscribe();
                    return updates;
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
        public void onReconnecting(int attempt) {
            log.warn("Alpaca Trading WebSocket: Reconnecting (attempt {})", attempt);
        }

        @Override
        public void onError(String message) {
            log.error("Alpaca Trading WebSocket: Error {}", message);
        }
    }
}
