package Service;

import api.MarketDataProvider;
import model.PortfolioSummary;
import model.Position;
import model.PositionValuation;
import model.User;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class PortfolioService {
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final BigDecimal ZERO_MONEY = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    private final MarketDataProvider marketDataProvider;

    public PortfolioService(MarketDataProvider marketDataProvider) {
        this.marketDataProvider = marketDataProvider;
    }

    public BigDecimal calculatePositionsValue(User user) {
        Objects.requireNonNull(user, "User cannot be null");
        return calculatePositionsValue(user, fetchCurrentPrices(user));
    }

    public BigDecimal calculatePositionsValue(User user, Map<String, BigDecimal> currentPrices) {
        Objects.requireNonNull(user, "User cannot be null");
        Objects.requireNonNull(currentPrices, "Current prices map cannot be null");

        BigDecimal total = ZERO_MONEY;
        for (Position position : user.getPortfolio().getPositions().values()) {
            BigDecimal currentPrice = requirePrice(position.getTicker(), currentPrices);
            total = total.add(position.getMarketValue(currentPrice));
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateTotalEquity(User user) {
        Objects.requireNonNull(user, "User cannot be null");
        return calculateTotalEquity(user, fetchCurrentPrices(user));
    }

    public BigDecimal calculateTotalEquity(User user, Map<String, BigDecimal> currentPrices) {
        Objects.requireNonNull(user, "User cannot be null");
        return user.getBalance().add(calculatePositionsValue(user, currentPrices)).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getUnrealizedProfitAndLoss(User user) {
        Objects.requireNonNull(user, "User cannot be null");
        return getUnrealizedProfitAndLoss(user, fetchCurrentPrices(user));
    }

    public BigDecimal getUnrealizedProfitAndLoss(User user, Map<String, BigDecimal> currentPrices) {
        Objects.requireNonNull(user, "User cannot be null");
        return calculateTotalEquity(user, currentPrices).subtract(user.getDeposit()).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getUnrealizedProfitAndLossPercent(User user) {
        Objects.requireNonNull(user, "User cannot be null");
        return getUnrealizedProfitAndLossPercent(user, fetchCurrentPrices(user));
    }

    public BigDecimal getUnrealizedProfitAndLossPercent(User user, Map<String, BigDecimal> currentPrices) {
        Objects.requireNonNull(user, "User cannot be null");
        BigDecimal deposit = user.getDeposit();
        if (deposit.compareTo(BigDecimal.ZERO) == 0) {
            return ZERO_MONEY;
        }
        BigDecimal pnl = getUnrealizedProfitAndLoss(user, currentPrices);
        return pnl.multiply(HUNDRED).divide(deposit, 2, RoundingMode.HALF_UP);
    }

    public PortfolioSummary getPortfolioSummary(User user) {
        Objects.requireNonNull(user, "User cannot be null");
        return getPortfolioSummary(user, fetchCurrentPrices(user));
    }

    public PortfolioSummary getPortfolioSummary(User user, Map<String, BigDecimal> currentPrices) {
        Objects.requireNonNull(user, "User cannot be null");
        Objects.requireNonNull(currentPrices, "Current prices map cannot be null");

        BigDecimal positionsMarketValue = calculatePositionsValue(user, currentPrices);
        BigDecimal totalEquity = user.getBalance().add(positionsMarketValue).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalPnL = totalEquity.subtract(user.getDeposit()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalPnLPercent = user.getDeposit().compareTo(BigDecimal.ZERO) == 0
                ? ZERO_MONEY
                : totalPnL.multiply(HUNDRED).divide(user.getDeposit(), 2, RoundingMode.HALF_UP);

        List<PositionValuation> valuations = new ArrayList<>();
        for (Position position : user.getPortfolio().getPositions().values()) {
            BigDecimal currentPrice = requirePrice(position.getTicker(), currentPrices);
            BigDecimal costBasis = position.getCostBasis();
            BigDecimal marketValue = position.getMarketValue(currentPrice);
            BigDecimal pnl = marketValue.subtract(costBasis).setScale(2, RoundingMode.HALF_UP);
            BigDecimal pnlPercent = position.getUnrealizedPnLPercent(currentPrice);
            BigDecimal weightPercent = positionsMarketValue.compareTo(BigDecimal.ZERO) == 0
                    ? ZERO_MONEY
                    : marketValue.multiply(HUNDRED).divide(positionsMarketValue, 2, RoundingMode.HALF_UP);

            valuations.add(new PositionValuation(
                    position.getTicker(),
                    position.getQuantity(),
                    position.getAveragePrice(),
                    currentPrice,
                    costBasis,
                    marketValue,
                    pnl,
                    pnlPercent,
                    weightPercent
            ));
        }

        return new PortfolioSummary(
                user.getBalance(),
                user.getDeposit(),
                positionsMarketValue,
                totalEquity,
                totalPnL,
                totalPnLPercent,
                List.copyOf(valuations)
        );
    }

    public Map<String, BigDecimal> getAssetAllocation(User user) {
        PortfolioSummary summary = getPortfolioSummary(user);
        Map<String, BigDecimal> allocation = new LinkedHashMap<>();
        for (PositionValuation pv : summary.positions()) {
            allocation.put(pv.ticker(), pv.portfolioWeightPercent());
        }
        return allocation;
    }

    private Map<String, BigDecimal> fetchCurrentPrices(User user) {
        Map<String, BigDecimal> prices = new LinkedHashMap<>();
        if (user.getPortfolio().isEmpty()) {
            return prices;
        }
        if (marketDataProvider == null) {
            throw new IllegalStateException("MarketDataProvider is not configured");
        }
        for (String ticker : user.getPortfolio().getPositions().keySet()) {
            prices.put(ticker, marketDataProvider.getCurrentPrice(ticker));
        }
        return prices;
    }

    private static BigDecimal requirePrice(String ticker, Map<String, BigDecimal> currentPrices) {
        BigDecimal price = currentPrices.get(ticker);
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Missing or invalid current price for ticker: " + ticker);
        }
        return price;
    }
}
