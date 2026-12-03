package org.autostox.core.domain.exception;

import org.autostox.core.CoreException;

public class OrderRejectedException extends CoreException {

    public OrderRejectedException() {
        super();
    }

    public OrderRejectedException(String message) {
        super(message);
    }

    public OrderRejectedException(String message, Throwable t) {
        super(message, t);
    }

    public OrderRejectedException(Throwable t) {
        super(t);
    }
}
