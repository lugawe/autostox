package org.autostox.core.domain.trading;

import java.util.UUID;

import org.autostox.core.domain.exception.ValidationException;

/**
 * Identifier of an {@link Order}, assigned by the caller before submitting so that {@link Fill}s can be matched to it
 * even if they arrive before the submission returns.
 *
 * @param value the identifier, at most 128 characters
 */
public record OrderId(String value) {

    public OrderId {
        if (value == null || value.isBlank()) {
            throw new ValidationException("Order ID must not be blank");
        }
        if (value.length() > 128) {
            throw new ValidationException("Order ID must not exceed 128 characters, but was " + value.length());
        }
    }

    @Override
    public String toString() {
        return value;
    }

    public static OrderId random() {
        return new OrderId(UUID.randomUUID().toString());
    }
}
