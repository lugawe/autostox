package org.autostox.server.adapters.in.api.rest;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import org.autostox.server.adapters.in.api.json.service.JsonTradingService;
import org.autostox.server.adapters.in.api.json.trading.JsonFill;
import org.autostox.server.adapters.in.api.json.trading.JsonOrder;
import org.autostox.server.adapters.in.api.json.trading.account.JsonAccount;

import io.smallrye.common.annotation.Blocking;
import io.smallrye.common.annotation.RunOnVirtualThread;
import io.smallrye.mutiny.Multi;
import org.jboss.resteasy.reactive.ResponseStatus;
import org.jboss.resteasy.reactive.RestStreamElementType;

@RunOnVirtualThread
@Path("/trading")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class TradingResource {

    private final JsonTradingService jsonTradingService;

    @Inject
    public TradingResource(JsonTradingService jsonTradingService) {
        this.jsonTradingService = jsonTradingService;
    }

    @GET
    @Path("/account")
    public JsonAccount getAccount() {

        return jsonTradingService.getAccount();
    }

    @GET
    @Path("/fills/stream")
    @Produces(MediaType.SERVER_SENT_EVENTS)
    @RestStreamElementType(MediaType.APPLICATION_JSON)
    @Blocking
    public Multi<JsonFill> streamFills() {

        return jsonTradingService.fills();
    }

    @POST
    @Path("/orders")
    @ResponseStatus(202)
    public JsonOrder submitOrder(JsonOrder order) {

        return jsonTradingService.submitOrder(order);
    }
}
