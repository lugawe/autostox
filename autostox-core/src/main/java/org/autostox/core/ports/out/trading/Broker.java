package org.autostox.core.ports.out.trading;

import java.util.concurrent.Flow;

import org.autostox.core.domain.trading.Fill;
import org.autostox.core.domain.trading.Order;
import org.autostox.core.domain.trading.account.Account;

public interface Broker {

    Account getAccount();

    void submitOrder(Order order);

    Flow.Publisher<Fill> fills();
}
