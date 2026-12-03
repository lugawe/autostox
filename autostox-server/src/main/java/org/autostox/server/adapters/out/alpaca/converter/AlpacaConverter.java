package org.autostox.server.adapters.out.alpaca.converter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.autostox.core.domain.exception.DomainExceptions;
import org.autostox.core.domain.instrument.Asset;
import org.autostox.core.domain.instrument.Symbol;
import org.autostox.core.domain.marketdata.Candle;
import org.autostox.core.domain.marketdata.CandleSeries;
import org.autostox.core.domain.marketdata.Interval;
import org.autostox.core.domain.marketdata.Quote;
import org.autostox.core.domain.money.Currency;
import org.autostox.core.domain.trading.Fill;
import org.autostox.core.domain.trading.LimitOrder;
import org.autostox.core.domain.trading.MarketOrder;
import org.autostox.core.domain.trading.Order;
import org.autostox.core.domain.trading.OrderId;
import org.autostox.core.domain.trading.Side;
import org.autostox.core.domain.trading.account.Account;
import org.autostox.core.domain.trading.account.Position;
import org.autostox.core.domain.trading.account.Positions;
import org.autostox.core.ports.out.ProviderException;

import markets.alpaca.client.openapi.data.model.StockBar;
import markets.alpaca.client.openapi.data.model.StockSnapshotsRespSingle;
import markets.alpaca.client.openapi.trading.model.Assets;
import markets.alpaca.client.openapi.trading.model.CreateOrderRequest;
import markets.alpaca.client.openapi.trading.model.OrderSide;
import markets.alpaca.client.openapi.trading.model.OrderType;
import markets.alpaca.client.openapi.trading.model.TimeInForce;
import markets.alpaca.client.ws.model.StockTrade;
import markets.alpaca.client.ws.model.TradeUpdate;

/** Alpaca prices are always USD, since no other currency is requested. */
@ApplicationScoped
public class AlpacaConverter {

    @Inject
    public AlpacaConverter() {}

    // Instruments

    public Asset toAsset(Assets asset) {
        String exchange = asset.getExchange() != null ? asset.getExchange().getValue() : null;
        return new Asset(null, new Symbol(asset.getSymbol()), asset.getName(), exchange, Currency.USD);
    }

    // Market data

    public CandleSeries toCandleSeries(Symbol symbol, Interval interval, List<StockBar> bars) {
        List<Candle> candles = bars.stream().map(this::toCandle).toList();
        return new CandleSeries(symbol, interval, Currency.USD, candles);
    }

    public Candle toCandle(StockBar bar) {
        return new Candle(
                bar.getT().toInstant(),
                toDecimal(bar.getO()),
                toDecimal(bar.getH()),
                toDecimal(bar.getL()),
                toDecimal(bar.getC()),
                bar.getV());
    }

    public String toTimeframe(Interval interval) {
        return switch (interval) {
            case MINUTES_1 -> "1Min";
            case MINUTES_5 -> "5Min";
            case HOURS_1 -> "1Hour";
            case DAYS_1 -> "1Day";
            case WEEKS_1 -> "1Week";
            case MONTHS_1 -> "1Month";
            case MONTHS_3 -> "3Month";
        };
    }

    public Quote toQuote(Symbol symbol, StockSnapshotsRespSingle snapshot) {

        if (snapshot.getLatestTrade() == null || snapshot.getDailyBar() == null || snapshot.getPrevDailyBar() == null) {
            throw DomainExceptions.createSymbolNotFound(symbol);
        }

        StockBar day = snapshot.getDailyBar();
        BigDecimal price = toDecimal(snapshot.getLatestTrade().getP());
        BigDecimal previousClose = toDecimal(snapshot.getPrevDailyBar().getC());
        BigDecimal change = price.subtract(previousClose);

        return new Quote(
                snapshot.getLatestTrade().getT().toInstant(),
                symbol,
                Currency.USD,
                price,
                toDecimal(day.getO()),
                toDecimal(day.getH()),
                toDecimal(day.getL()),
                previousClose,
                change,
                change.multiply(BigDecimal.valueOf(100)).divide(previousClose, 6, RoundingMode.HALF_UP),
                day.getV());
    }

    public Quote applyTrade(Quote quote, StockTrade trade) {
        Instant timestamp = OffsetDateTime.parse(trade.timestamp()).toInstant();
        return quote.updatePrice(timestamp, trade.price(), quote.volume() + trade.size());
    }

    // Trading

    public Account toAccount(
            markets.alpaca.client.openapi.trading.model.Account account,
            List<markets.alpaca.client.openapi.trading.model.Position> positions) {

        // Cash turns negative when a margin account borrows; nothing is then available for buying.
        BigDecimal cash = new BigDecimal(account.getCash()).max(BigDecimal.ZERO);

        return new Account(
                cash,
                new Positions(positions.stream()
                        .map(this::toPosition)
                        .collect(Collectors.toMap(Position::symbol, Function.identity()))));
    }

    public Position toPosition(markets.alpaca.client.openapi.trading.model.Position position) {
        Symbol symbol = new Symbol(position.getSymbol());
        BigDecimal quantity = new BigDecimal(position.getQty());
        if (quantity.signum() < 0) {
            throw new ProviderException("Short positions are not supported: " + symbol + " " + quantity);
        }
        return new Position(symbol, quantity, new BigDecimal(position.getAvgEntryPrice()));
    }

    public CreateOrderRequest toCreateOrderRequest(Order order) {

        CreateOrderRequest request = new CreateOrderRequest()
                .clientOrderId(order.id().value())
                .symbol(order.symbol().value())
                .side(toOrderSide(order.side()))
                .qty(order.quantity().toPlainString())
                .timeInForce(TimeInForce.DAY);

        return switch (order) {
            case MarketOrder _ -> request.type(OrderType.MARKET);
            case LimitOrder limit ->
                request.type(OrderType.LIMIT).limitPrice(limit.limitPrice().toPlainString());
        };
    }

    /**
     * @return the execution, or empty if the update is not a (partial) fill
     */
    public Optional<Fill> toFill(TradeUpdate update) {
        if (!"fill".equals(update.event()) && !"partial_fill".equals(update.event())) {
            return Optional.empty();
        }
        return Optional.of(new Fill(
                OffsetDateTime.parse(update.timestamp()).toInstant(),
                new OrderId(update.order().clientOrderId()),
                new Symbol(update.order().symbol()),
                toSide(update.order().side()),
                new BigDecimal(update.qty()),
                new BigDecimal(update.price())));
    }

    // Helpers

    private static OrderSide toOrderSide(Side side) {
        return switch (side) {
            case BUY -> OrderSide.BUY;
            case SELL -> OrderSide.SELL;
        };
    }

    private static Side toSide(String side) {
        return switch (side) {
            case "buy" -> Side.BUY;
            case "sell" -> Side.SELL;
            default -> throw new ProviderException("Unknown order side: " + side);
        };
    }

    private static BigDecimal toDecimal(Double value) {
        return BigDecimal.valueOf(value);
    }
}
