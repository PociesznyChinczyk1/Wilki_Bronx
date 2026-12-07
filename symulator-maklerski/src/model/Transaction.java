package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Transaction(
        long id,
        long userId,
        String ticker,
        TransactionType type,
        BigDecimal quantity,
        BigDecimal pricePerShare,
        BigDecimal totalAmount,
        LocalDateTime timestamp
) {}