package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public record Transaction(
        long id,
        long userId,
        String ticker,
        TransactionType type,
        BigDecimal quantity,
        BigDecimal pricePerShare,
        BigDecimal commission,
        BigDecimal totalAmount,
        LocalDateTime timestamp
) {
    public Transaction {
        Objects.requireNonNull(ticker, "Ticker cannot be null");
        Objects.requireNonNull(type, "Transaction type cannot be null");
        Objects.requireNonNull(quantity, "Quantity cannot be null");
        Objects.requireNonNull(pricePerShare, "Price per share cannot be null");
        Objects.requireNonNull(commission, "Commission cannot be null");
        Objects.requireNonNull(totalAmount, "Total amount cannot be null");
        Objects.requireNonNull(timestamp, "Timestamp cannot be null");
    }
}
