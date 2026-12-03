package org.autostox.server.adapters.in.api.json.trading;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import org.eclipse.microprofile.openapi.annotations.media.DiscriminatorMapping;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
        description = "Instruction to buy or sell an instrument",
        discriminatorProperty = "type",
        discriminatorMapping = {
            @DiscriminatorMapping(value = "MARKET", schema = JsonMarketOrder.class),
            @DiscriminatorMapping(value = "LIMIT", schema = JsonLimitOrder.class),
        })
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({@JsonSubTypes.Type(JsonMarketOrder.class), @JsonSubTypes.Type(JsonLimitOrder.class)})
public abstract class JsonOrder {

    @Schema(description = "Order ID, generated if missing", examples = "2f1c0f0e-8d7b-4c55-9a51-3e6f0b1d2a77")
    @JsonProperty("id")
    private String id;

    @Schema(description = "Ticker symbol", examples = "AAPL")
    @JsonProperty("symbol")
    private String symbol;

    @Schema(description = "Whether to buy or sell")
    @JsonProperty("side")
    private JsonSide side;

    @Schema(description = "Number of units", examples = "1.5")
    @JsonProperty("quantity")
    private BigDecimal quantity;

    protected JsonOrder() {}

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public JsonSide getSide() {
        return side;
    }

    public void setSide(JsonSide side) {
        this.side = side;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }
}
