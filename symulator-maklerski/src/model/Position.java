package model;

import exception.InsufficientSharesException;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Position {
    private static final int PRICE_SCALE = 4;

    private final String ticker;
    private BigDecimal quantity;
    private BigDecimal averagePrice;

    public Position(String ticker, BigDecimal quantity, BigDecimal averagePrice) {
        if (ticker == null || ticker.isBlank()) {
            throw new IllegalArgumentException("Ticker cannot be blank");
        }
        validatePositive(quantity, "Quantity");
        validatePositive(averagePrice, "Average price");

        this.ticker = ticker.trim().toUpperCase();
        this.quantity = quantity;
        this.averagePrice = averagePrice.setScale(PRICE_SCALE, RoundingMode.HALF_UP);
    }

    public void addShares(BigDecimal addedQuantity, BigDecimal pricePerShare) {
        validatePositive(addedQuantity, "Quantity");
        validatePositive(pricePerShare, "Price");

        BigDecimal currentCost = this.averagePrice.multiply(this.quantity);
        BigDecimal addedCost = pricePerShare.multiply(addedQuantity);
        this.quantity = this.quantity.add(addedQuantity);
        this.averagePrice = currentCost.add(addedCost)
                .divide(this.quantity, PRICE_SCALE, RoundingMode.HALF_UP);
    }

    public void reduceShares(BigDecimal reducedQuantity) {
        validatePositive(reducedQuantity, "Quantity");
        if (reducedQuantity.compareTo(this.quantity) > 0) {
            throw new InsufficientSharesException("Not enough shares of " + ticker + " to sell");
        }
        this.quantity = this.quantity.subtract(reducedQuantity);
    }

    public BigDecimal getCostBasis() {
        return this.quantity.multiply(this.averagePrice).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getMarketValue(BigDecimal currentPrice) {
        validatePositive(currentPrice, "Current price");
        return this.quantity.multiply(currentPrice).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getUnrealizedPnL(BigDecimal currentPrice) {
        return getMarketValue(currentPrice).subtract(getCostBasis());
    }

    public BigDecimal getUnrealizedPnLPercent(BigDecimal currentPrice) {
        BigDecimal costBasis = getCostBasis();
        if (costBasis.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return getUnrealizedPnL(currentPrice)
                .multiply(BigDecimal.valueOf(100))
                .divide(costBasis, 2, RoundingMode.HALF_UP);
    }

    public String getTicker() {
        return ticker;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public BigDecimal getAveragePrice() {
        return averagePrice;
    }

    private static void validatePositive(BigDecimal value, String fieldName) {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(fieldName + " must be greater than zero");
        }
    }

    @Override
    public String toString() {
        return "Position{" +
                "ticker='" + ticker + '\'' +
                ", quantity=" + quantity +
                ", averagePrice=" + averagePrice +
                '}';
    }
}
