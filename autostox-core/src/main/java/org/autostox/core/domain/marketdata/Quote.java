package org.autostox.core.domain.marketdata;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Objects;
import java.util.function.Function;

import org.autostox.core.domain.instrument.Symbol;
import org.autostox.core.domain.money.Currency;

/**
 * Snapshot of the current state of an instrument: "what is the price right now and how did it move today?".
 *
 * @param timestamp time of the last price update
 * @param symbol ticker symbol, e.g. {@code AAPL}
 * @param currency currency of all prices, e.g. {@code USD}
 * @param price last traded price; the closing price if the market is closed
 * @param open first price of the current trading day
 * @param high highest price of the current trading day
 * @param low lowest price of the current trading day
 * @param previousClose closing price of the previous trading day
 * @param change absolute change of {@code price} compared to {@code previousClose}
 * @param percentChange change in percent compared to {@code previousClose}, e.g. {@code 0.5} for +0.5%
 * @param volume number of units traded on the current trading day
 */
public record Quote(
        Instant timestamp,
        Symbol symbol,
        Currency currency,
        BigDecimal price,
        BigDecimal open,
        BigDecimal high,
        BigDecimal low,
        BigDecimal previousClose,
        BigDecimal change,
        BigDecimal percentChange,
        long volume) {

    public Quote updatePrice(Instant timestamp, BigDecimal price, long volume) {

        BigDecimal change = price.subtract(previousClose);
        BigDecimal percentChange =
                change.multiply(BigDecimal.valueOf(100)).divide(previousClose, 6, RoundingMode.HALF_UP);

        return new Quote(
                timestamp,
                symbol,
                currency,
                price,
                open,
                high.max(price),
                low.min(price),
                previousClose,
                change,
                percentChange,
                volume);
    }

    public Quote updateCurrency(Currency newCurrency, Function<BigDecimal, BigDecimal> converter) {
        return new Quote(
                timestamp,
                symbol,
                Objects.requireNonNull(newCurrency),
                converter.apply(price),
                converter.apply(open),
                converter.apply(high),
                converter.apply(low),
                converter.apply(previousClose),
                converter.apply(change),
                percentChange,
                volume);
    }
}
