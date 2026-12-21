package model;

import java.math.BigDecimal;

public record PositionValuation(
        String ticker,
        BigDecimal quantity,
        BigDecimal averagePrice,
        BigDecimal currentPrice,
        BigDecimal costBasis,
        BigDecimal marketValue,
        BigDecimal unrealizedPnL,
        BigDecimal unrealizedPnLPercent,
        BigDecimal portfolioWeightPercent
) {}
