package org.autostox.server.adapters.out.alpaca;

import java.util.List;

import jakarta.annotation.PreDestroy;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import org.autostox.core.domain.exception.DomainExceptions;
import org.autostox.core.domain.instrument.Instrument;
import org.autostox.core.domain.trading.Fill;
import org.autostox.core.domain.trading.Order;
import org.autostox.core.domain.trading.account.Account;
import org.autostox.server.adapters.out.alpaca.converter.AlpacaConverter;

import io.quarkus.cache.CacheResult;
import io.smallrye.mutiny.Multi;
import markets.alpaca.client.AlpacaCredentials;
import markets.alpaca.client.openapi.trading.api.AccountsApi;
import markets.alpaca.client.openapi.trading.api.AssetsApi;
import markets.alpaca.client.openapi.trading.api.OrdersApi;
import markets.alpaca.client.openapi.trading.api.PositionsApi;
import markets.alpaca.client.openapi.trading.http.ApiException;
import markets.alpaca.client.openapi.trading.model.AssetClass;
import markets.alpaca.client.openapi.trading.model.Assets;
import markets.alpaca.client.openapi.trading.model.Position;
import markets.alpaca.client.ws.TradingEnvironment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Singleton
public class AlpacaTradingClient {

    private static final Logger log = LoggerFactory.getLogger(AlpacaTradingClient.class);

    private final AlpacaConverter alpacaConverter;
    private final AssetsApi assets;
    private final AccountsApi accounts;
    private final PositionsApi positions;
    private final OrdersApi orders;
    private final AlpacaTradingStream tradingStream;

    @Inject
    public AlpacaTradingClient(
            AlpacaConverter alpacaConverter,
            AssetsApi assets,
            AccountsApi accounts,
            PositionsApi positions,
            OrdersApi orders,
            AlpacaCredentials credentials,
            TradingEnvironment environment) {

        this.alpacaConverter = alpacaConverter;
        this.assets = assets;
        this.accounts = accounts;
        this.positions = positions;
        this.orders = orders;
        this.tradingStream = new AlpacaTradingStream(credentials, environment);
    }

    @PreDestroy
    public void close() {
        tradingStream.close();
    }

    @CacheResult(cacheName = "instruments")
    public List<Instrument> getInstruments() {
        log.info("Alpaca API: Request tradable assets");
        // TODO: Wait for an SDK update. alpaca-java 0.2.1 fails on asset attributes it does not know yet
        // (e.g. has_options_extended_hours), so searching instruments currently fails with a provider error.
        List<Assets> result =
                AlpacaCalls.call(() -> assets.getV2Assets("active", AssetClass.US_EQUITY.getValue(), null, null));
        return result.stream().<Instrument>map(alpacaConverter::toAsset).toList();
    }

    public Account getAccount() {
        log.info("Alpaca API: Request account");
        markets.alpaca.client.openapi.trading.model.Account account = AlpacaCalls.call(accounts::getAccount);
        List<Position> openPositions = AlpacaCalls.call(positions::getAllOpenPositions);
        return alpacaConverter.toAccount(account, openPositions);
    }

    public void submitOrder(Order order) {
        log.info("Alpaca API: Submit order {}", order);
        markets.alpaca.client.openapi.trading.model.Order created = AlpacaCalls.call(() -> {
            try {
                return orders.postOrder(alpacaConverter.toCreateOrderRequest(order));
            } catch (ApiException e) {
                if (e.getCode() == 403 || e.getCode() == 422) {
                    throw DomainExceptions.createOrderRejected(order, e, errorMessage(e));
                }
                throw e;
            }
        });
        log.info("Alpaca API: Order {} accepted with status {}", created.getId(), created.getStatus());
    }

    public Multi<Fill> fills() {
        return tradingStream.updates().onItem().transformToIterable(update -> {
            // A single malformed update must not terminate the stream for all subscribers.
            try {
                return alpacaConverter.toFill(update).stream().toList();
            } catch (RuntimeException e) {
                log.error("Alpaca Trading WebSocket: Skip unreadable update {}", update, e);
                return List.of();
            }
        });
    }

    private String errorMessage(ApiException e) {
        try {
            return markets.alpaca.client.openapi.trading.model.Error.fromJson(e.getResponseBody())
                    .getMessage();
        } catch (Exception _) {
        }
        return e.getResponseBody();
    }
}
