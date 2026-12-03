package org.autostox.server.adapters.in.api.json.trading;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Order at the limit price or better")
@JsonTypeName("LIMIT")
public class JsonLimitOrder extends JsonOrder {

    @Schema(description = "Worst acceptable price per unit", examples = "340.00")
    @JsonProperty("limit_price")
    private BigDecimal limitPrice;

    public JsonLimitOrder() {}

    public BigDecimal getLimitPrice() {
        return limitPrice;
    }

    public void setLimitPrice(BigDecimal limitPrice) {
        this.limitPrice = limitPrice;
    }
}
