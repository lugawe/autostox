package org.autostox.server.adapters.in.api.json.trading;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Execution of an order")
@JsonIgnoreProperties(ignoreUnknown = true)
public class JsonFill {

    @Schema(description = "Time of execution (Unix seconds, UTC)", examples = "1795132800")
    @JsonProperty("timestamp")
    private long timestamp;

    @Schema(description = "ID of the executed order", examples = "2f1c0f0e-8d7b-4c55-9a51-3e6f0b1d2a77")
    @JsonProperty("order_id")
    private String orderId;

    @Schema(description = "Ticker symbol", examples = "AAPL")
    @JsonProperty("symbol")
    private String symbol;

    @Schema(description = "Whether units were bought or sold")
    @JsonProperty("side")
    private JsonSide side;

    @Schema(description = "Executed units", examples = "1.5")
    @JsonProperty("quantity")
    private BigDecimal quantity;

    @Schema(description = "Price per unit", examples = "342.56")
    @JsonProperty("price")
    private BigDecimal price;

    public JsonFill() {}

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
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

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}
