package org.autostox.server.adapters.in.api.json.trading.account;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Held units of an instrument")
@JsonIgnoreProperties(ignoreUnknown = true)
public class JsonPosition {

    @Schema(description = "Ticker symbol", examples = "AAPL")
    @JsonProperty("symbol")
    private String symbol;

    @Schema(description = "Number of units held", examples = "10")
    @JsonProperty("quantity")
    private BigDecimal quantity;

    @Schema(description = "Average price paid per unit", examples = "342.56")
    @JsonProperty("average_price")
    private BigDecimal averagePrice;

    public JsonPosition() {}

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getAveragePrice() {
        return averagePrice;
    }

    public void setAveragePrice(BigDecimal averagePrice) {
        this.averagePrice = averagePrice;
    }
}
