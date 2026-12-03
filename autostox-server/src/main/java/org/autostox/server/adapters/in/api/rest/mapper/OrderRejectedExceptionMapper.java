package org.autostox.server.adapters.in.api.rest.mapper;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import org.autostox.core.domain.exception.OrderRejectedException;
import org.autostox.server.adapters.in.api.json.converter.JsonConverter;

@Provider
@ApplicationScoped
public class OrderRejectedExceptionMapper implements ExceptionMapper<OrderRejectedException> {

    private final JsonConverter jsonConverter;

    @Inject
    public OrderRejectedExceptionMapper(JsonConverter jsonConverter) {
        this.jsonConverter = jsonConverter;
    }

    @Override
    public Response toResponse(OrderRejectedException exception) {
        return Response.status(422)
                .type(MediaType.APPLICATION_JSON)
                .entity(jsonConverter.toJsonError(422, exception.reason()))
                .build();
    }
}
