package org.autostox.server.adapters.out.marketdata;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.autostox.core.domain.instrument.Symbol;
import org.autostox.core.domain.marketdata.CandleQuery;
import org.autostox.core.domain.marketdata.CandleSeries;
import org.autostox.core.domain.marketdata.Quote;
import org.autostox.core.ports.out.marketdata.MarketDataProvider;
import org.autostox.server.adapters.out.alpaca.AlpacaMarketDataClient;
import org.autostox.server.adapters.out.alpaca.converter.AlpacaConverter;

import io.smallrye.mutiny.Multi;

@ApplicationScoped
public class AlpacaMarketDataProvider implements MarketDataProvider {

    private final AlpacaConverter converter;
    private final AlpacaMarketDataClient client;

    @Inject
    public AlpacaMarketDataProvider(AlpacaConverter converter, AlpacaMarketDataClient client) {
        this.converter = converter;
        this.client = client;
    }

    @Override
    public CandleSeries getCandles(Symbol symbol, CandleQuery query) {
        return query.interval().isIntraday()
                ? client.getIntradayCandleSeries(symbol, query)
                : client.getCandleSeries(symbol, query);
    }

    @Override
    public Quote getQuote(Symbol symbol) {
        return client.getQuote(symbol);
    }

    @Override
    public Multi<Quote> streamQuotes(Symbol symbol) {
        Quote quote = client.getQuote(symbol);
        return client.streamTrades(symbol).onItem().scan(() -> quote, converter::applyTrade);
    }
}
