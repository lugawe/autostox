package org.autostox.server.adapters.in.api.json.trading;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Whether to buy or sell")
public enum JsonSide {
    BUY,
    SELL
}
