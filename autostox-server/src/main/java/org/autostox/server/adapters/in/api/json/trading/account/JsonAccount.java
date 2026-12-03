package org.autostox.server.adapters.in.api.json.trading.account;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Trading account")
@JsonIgnoreProperties(ignoreUnknown = true)
public class JsonAccount {

    @Schema(description = "Cash available for buying", examples = "10000.00")
    @JsonProperty("cash")
    private BigDecimal cash;

    @Schema(description = "Open positions")
    @JsonProperty("positions")
    private List<JsonPosition> positions;

    public JsonAccount() {}

    public BigDecimal getCash() {
        return cash;
    }

    public void setCash(BigDecimal cash) {
        this.cash = cash;
    }

    public List<JsonPosition> getPositions() {
        return positions;
    }

    public void setPositions(List<JsonPosition> positions) {
        this.positions = positions;
    }
}
