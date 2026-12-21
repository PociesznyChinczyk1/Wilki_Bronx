package model;

import java.math.BigDecimal;
import java.util.List;

public record PortfolioSummary(
        BigDecimal cashBalance,
        BigDecimal totalDeposit,
        BigDecimal positionsMarketValue,
        BigDecimal totalEquity,
        BigDecimal totalUnrealizedPnL,
        BigDecimal totalUnrealizedPnLPercent,
        List<PositionValuation> positions
) {}
