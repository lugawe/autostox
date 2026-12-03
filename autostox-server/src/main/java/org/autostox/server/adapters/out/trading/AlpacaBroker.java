package org.autostox.server.adapters.out.trading;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.autostox.core.domain.trading.Fill;
import org.autostox.core.domain.trading.Order;
import org.autostox.core.domain.trading.account.Account;
import org.autostox.core.ports.out.trading.Broker;
import org.autostox.server.adapters.out.alpaca.AlpacaTradingClient;

import io.smallrye.mutiny.Multi;

@ApplicationScoped
public class AlpacaBroker implements Broker {

    private final AlpacaTradingClient client;

    @Inject
    public AlpacaBroker(AlpacaTradingClient client) {
        this.client = client;
    }

    @Override
    public Account getAccount() {
        return client.getAccount();
    }

    @Override
    public void submitOrder(Order order) {
        client.submitOrder(order);
    }

    @Override
    public Multi<Fill> fills() {
        return client.fills();
    }
}
