package org.autostox.core.ports.in.trading;

import java.util.concurrent.Flow;

import org.autostox.core.domain.trading.Fill;
import org.autostox.core.domain.trading.Order;
import org.autostox.core.domain.trading.account.Account;

public interface TradingService {

    Account getAccount();

    Flow.Publisher<Fill> fills();

    void submitOrder(Order order);
}
