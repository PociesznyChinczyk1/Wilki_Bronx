package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public record Candle(
        LocalDateTime timestamp,
        BigDecimal open,
        BigDecimal high,
        BigDecimal low,
        BigDecimal close
) {
    public Candle {
        Objects.requireNonNull(timestamp, "Timestamp cannot be null");
        Objects.requireNonNull(open, "Open price cannot be null");
        Objects.requireNonNull(high, "High price cannot be null");
        Objects.requireNonNull(low, "Low price cannot be null");
        Objects.requireNonNull(close, "Close price cannot be null");
    }
}
