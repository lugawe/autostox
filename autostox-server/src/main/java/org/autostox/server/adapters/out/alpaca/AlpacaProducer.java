package org.autostox.server.adapters.out.alpaca;

import java.util.Locale;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Singleton;

import org.autostox.server.adapters.out.alpaca.config.AlpacaConfig;

import markets.alpaca.client.AlpacaClientFactory;
import markets.alpaca.client.AlpacaCredentials;
import markets.alpaca.client.TradingApiEnvironment;
import markets.alpaca.client.openapi.data.api.StockApi;
import markets.alpaca.client.openapi.data.model.StockHistoricalFeed;
import markets.alpaca.client.openapi.data.model.StockLatestFeed;
import markets.alpaca.client.openapi.trading.api.AccountsApi;
import markets.alpaca.client.openapi.trading.api.AssetsApi;
import markets.alpaca.client.openapi.trading.api.OrdersApi;
import markets.alpaca.client.openapi.trading.api.PositionsApi;
import markets.alpaca.client.openapi.trading.http.ApiClient;
import markets.alpaca.client.ws.StockSource;
import markets.alpaca.client.ws.TradingEnvironment;

@ApplicationScoped
public class AlpacaProducer {

    public AlpacaProducer() {}

    @Produces
    @Singleton
    public AlpacaCredentials produceCredentials(AlpacaConfig config) {
        return new AlpacaCredentials(config.apiKeyId(), config.apiSecretKey());
    }

    // Market data

    @Produces
    @Singleton
    public StockApi produceStockApi(AlpacaCredentials credentials) {
        return new StockApi(AlpacaClientFactory.dataClient(credentials));
    }

    @Produces
    @Singleton
    public StockHistoricalFeed produceHistoricalFeed(AlpacaConfig config) {
        return StockHistoricalFeed.fromValue(config.feed());
    }

    @Produces
    @Singleton
    public StockLatestFeed produceLatestFeed(AlpacaConfig config) {
        return StockLatestFeed.fromValue(config.feed());
    }

    @Produces
    @Singleton
    public StockSource produceStockSource(AlpacaConfig config) {
        return StockSource.valueOf(config.feed().toUpperCase(Locale.ROOT));
    }

    // Trading

    @Produces
    @Singleton
    public ApiClient produceTradingClient(AlpacaCredentials credentials, AlpacaConfig config) {
        return AlpacaClientFactory.tradingClient(credentials, config.tradingEnvironment());
    }

    @Produces
    @Singleton
    public AssetsApi produceAssetsApi(ApiClient tradingClient) {
        return new AssetsApi(tradingClient);
    }

    @Produces
    @Singleton
    public AccountsApi produceAccountsApi(ApiClient tradingClient) {
        return new AccountsApi(tradingClient);
    }

    @Produces
    @Singleton
    public PositionsApi producePositionsApi(ApiClient tradingClient) {
        return new PositionsApi(tradingClient);
    }

    @Produces
    @Singleton
    public OrdersApi produceOrdersApi(ApiClient tradingClient) {
        return new OrdersApi(tradingClient);
    }

    @Produces
    @Singleton
    public TradingEnvironment produceTradingEnvironment(AlpacaConfig config) {
        return config.tradingEnvironment() == TradingApiEnvironment.PRODUCTION
                ? TradingEnvironment.PRODUCTION
                : TradingEnvironment.PAPER;
    }
}
