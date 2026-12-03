package org.autostox.server.adapters.in.api.mcp;

import java.math.BigDecimal;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import org.autostox.server.adapters.in.api.json.service.JsonTradingService;
import org.autostox.server.adapters.in.api.json.trading.JsonLimitOrder;
import org.autostox.server.adapters.in.api.json.trading.JsonMarketOrder;
import org.autostox.server.adapters.in.api.json.trading.JsonOrder;
import org.autostox.server.adapters.in.api.json.trading.JsonSide;
import org.autostox.server.adapters.in.api.json.trading.account.JsonAccount;
import org.autostox.server.adapters.in.api.mcp.interceptor.CoreErrors;

import io.quarkiverse.mcp.server.Tool;
import io.quarkiverse.mcp.server.ToolArg;

@Singleton
@CoreErrors
public class TradingTools {

    private final JsonTradingService jsonTradingService;

    @Inject
    public TradingTools(JsonTradingService jsonTradingService) {
        this.jsonTradingService = jsonTradingService;
    }

    @Tool(
            name = "get_account",
            description = "Returns the cash available for buying and the open positions of the trading account.",
            annotations =
                    @Tool.Annotations(
                            readOnlyHint = true,
                            destructiveHint = false,
                            idempotentHint = true,
                            openWorldHint = true))
    public JsonAccount getAccount() {

        return jsonTradingService.getAccount();
    }

    @Tool(
            name = "submit_market_order",
            description = "Buys or sells an instrument (stock or ETF) at the next available price.",
            annotations =
                    @Tool.Annotations(
                            readOnlyHint = false,
                            destructiveHint = true,
                            idempotentHint = false,
                            openWorldHint = true))
    public JsonOrder submitMarketOrder(
            @ToolArg(description = "Ticker symbol of the instrument, e.g. a stock (AAPL) or an ETF (QQQ)")
                    String symbol,
            @ToolArg(description = "Whether to buy or sell") JsonSide side,
            @ToolArg(description = "Number of units, e.g. 1.5") BigDecimal quantity,
            @ToolArg(description = "Order ID, generated if missing", required = false) String id) {

        JsonOrder order = new JsonMarketOrder();
        order.setId(id);
        order.setSymbol(symbol);
        order.setSide(side);
        order.setQuantity(quantity);

        return jsonTradingService.submitOrder(order);
    }

    @Tool(
            name = "submit_limit_order",
            description = "Buys or sells an instrument (stock or ETF) at the limit price or better.",
            annotations =
                    @Tool.Annotations(
                            readOnlyHint = false,
                            destructiveHint = true,
                            idempotentHint = false,
                            openWorldHint = true))
    public JsonOrder submitLimitOrder(
            @ToolArg(description = "Ticker symbol of the instrument, e.g. a stock (AAPL) or an ETF (QQQ)")
                    String symbol,
            @ToolArg(description = "Whether to buy or sell") JsonSide side,
            @ToolArg(description = "Number of units, e.g. 1.5") BigDecimal quantity,
            @ToolArg(description = "Worst acceptable price per unit, e.g. 340.00") BigDecimal limitPrice,
            @ToolArg(description = "Order ID, generated if missing", required = false) String id) {

        JsonLimitOrder order = new JsonLimitOrder();
        order.setId(id);
        order.setSymbol(symbol);
        order.setSide(side);
        order.setQuantity(quantity);
        order.setLimitPrice(limitPrice);

        return jsonTradingService.submitOrder(order);
    }
}
