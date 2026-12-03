package org.autostox.core.domain.marketdata;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.function.Function;

/**
 * Summary of the price movement of an instrument over one time period (e.g. one day or five minutes),
 * also known as OHLC (open, high, low, close).
 *
 * @param timestamp start of the period
 * @param open first traded price in the period
 * @param high highest traded price in the period
 * @param low lowest traded price in the period
 * @param close last traded price in the period
 * @param volume number of units traded in the period
 */
public record Candle(
        Instant timestamp, BigDecimal open, BigDecimal high, BigDecimal low, BigDecimal close, long volume) {

    public Direction getDirection() {
        int compared = close.compareTo(open);
        return switch (Integer.signum(compared)) {
            case 1 -> Direction.UP;
            case -1 -> Direction.DOWN;
            default -> Direction.FLAT;
        };
    }

    public Candle convert(Function<BigDecimal, BigDecimal> converter) {
        return new Candle(
                timestamp,
                converter.apply(open),
                converter.apply(high),
                converter.apply(low),
                converter.apply(close),
                volume);
    }
}
