package org.autostox.server.adapters.out.alpaca;

import java.util.concurrent.Callable;

import org.autostox.core.CoreException;
import org.autostox.core.domain.exception.DomainExceptions;
import org.autostox.core.domain.instrument.Symbol;
import org.autostox.core.ports.out.ProviderException;

import markets.alpaca.client.openapi.data.http.ApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AlpacaCalls {

    private static final Logger log = LoggerFactory.getLogger(AlpacaCalls.class);

    private AlpacaCalls() {}

    public static <T> T call(Callable<T> call) {
        try {
            return call.call();
        } catch (CoreException e) {
            throw e;
        } catch (Exception e) {
            log.error("Alpaca API: Request failed: {}", e.getMessage());
            throw new ProviderException("Alpaca API request failed", e);
        }
    }

    public static <T> T call(Symbol symbol, Callable<T> call) {
        return call(() -> {
            try {
                return call.call();
            } catch (ApiException e) {
                if (e.getCode() == 404) {
                    throw DomainExceptions.createSymbolNotFound(symbol);
                }
                throw e;
            }
        });
    }
}
