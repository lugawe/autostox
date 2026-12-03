package org.autostox.server.adapters.in.api.json.trading;

import com.fasterxml.jackson.annotation.JsonTypeName;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Order at the next available price")
@JsonTypeName("MARKET")
public class JsonMarketOrder extends JsonOrder {

    public JsonMarketOrder() {}
}
