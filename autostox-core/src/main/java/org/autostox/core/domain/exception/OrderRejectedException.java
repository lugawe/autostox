package org.autostox.core.domain.exception;

import org.autostox.core.CoreException;

public class OrderRejectedException extends CoreException {

    private final String reason;

    public OrderRejectedException(String message) {
        this(message, null, message);
    }

    public OrderRejectedException(String message, Throwable t, String reason) {
        super(message, t);
        this.reason = reason;
    }

    public String reason() {
        return reason;
    }
}
