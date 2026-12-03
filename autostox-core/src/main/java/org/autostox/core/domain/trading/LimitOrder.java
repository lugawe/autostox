package org.autostox.core.domain.trading;

import java.math.BigDecimal;

import org.autostox.core.domain.exception.ValidationException;
import org.autostox.core.domain.instrument.Symbol;

/**
 * Order that is executed only at the limit price or better.
 *
 * @param id identifier assigned by the caller
 * @param symbol ticker symbol, e.g. {@code AAPL}
 * @param side whether to buy or sell
 * @param quantity number of units, always positive
 * @param limitPrice worst acceptable price per unit, always positive
 */
public record LimitOrder(OrderId id, Symbol symbol, Side side, BigDecimal quantity, BigDecimal limitPrice)
        implements Order {

    public LimitOrder {
        if (id == null) {
            throw new ValidationException("Order ID must not be null");
        }
        if (symbol == null) {
            throw new ValidationException("Symbol must not be null");
        }
        if (side == null) {
            throw new ValidationException("Side must not be null");
        }
        if (quantity == null || quantity.signum() <= 0) {
            throw new ValidationException("Quantity must be positive, but was " + quantity);
        }
        if (limitPrice == null || limitPrice.signum() <= 0) {
            throw new ValidationException("Limit price must be positive, but was " + limitPrice);
        }
    }

    public static LimitOrder buy(Symbol symbol, BigDecimal quantity, BigDecimal limitPrice) {
        return new LimitOrder(OrderId.random(), symbol, Side.BUY, quantity, limitPrice);
    }

    public static LimitOrder sell(Symbol symbol, BigDecimal quantity, BigDecimal limitPrice) {
        return new LimitOrder(OrderId.random(), symbol, Side.SELL, quantity, limitPrice);
    }
}
