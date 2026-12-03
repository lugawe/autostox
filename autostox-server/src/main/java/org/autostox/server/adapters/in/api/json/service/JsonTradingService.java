package org.autostox.server.adapters.in.api.json.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.autostox.core.domain.trading.Order;
import org.autostox.core.ports.in.trading.TradingService;
import org.autostox.server.adapters.in.api.json.converter.JsonConverter;
import org.autostox.server.adapters.in.api.json.trading.JsonFill;
import org.autostox.server.adapters.in.api.json.trading.JsonOrder;
import org.autostox.server.adapters.in.api.json.trading.account.JsonAccount;

import io.smallrye.mutiny.Multi;

@ApplicationScoped
public class JsonTradingService {

    private final JsonConverter jsonConverter;
    private final TradingService tradingService;

    @Inject
    public JsonTradingService(JsonConverter jsonConverter, TradingService tradingService) {
        this.jsonConverter = jsonConverter;
        this.tradingService = tradingService;
    }

    public JsonAccount getAccount() {
        return jsonConverter.toJsonAccount(tradingService.getAccount());
    }

    public Multi<JsonFill> fills() {
        return Multi.createFrom().publisher(tradingService.fills()).map(jsonConverter::toJsonFill);
    }

    public JsonOrder submitOrder(JsonOrder order) {
        Order o = jsonConverter.toOrder(order);
        tradingService.submitOrder(o);
        return jsonConverter.toJsonOrder(o);
    }
}
