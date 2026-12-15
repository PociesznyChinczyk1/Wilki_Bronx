package Service;

import model.Transaction;
import model.TransactionType;
import model.User;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TradingService {

    public Transaction buyShares(User user, String ticker, BigDecimal quantity, BigDecimal pricePerShare){
        validatePositive(quantity);
        BigDecimal totalCost = quantity.multiply(pricePerShare);
        user.reduceBalance(totalCost);
        user.getPortfolio().addPosition(ticker, quantity, pricePerShare);
        return new Transaction(
                0L,
                user.getID(),
                ticker,
                TransactionType.BUY,
                quantity,
                pricePerShare,
                totalCost,
                LocalDateTime.now()
        );
    }

    public Transaction sellShares(User user, String ticker, BigDecimal quantity, BigDecimal pricePerShare){
        BigDecimal totalRevenue = quantity.multiply(pricePerShare);
        user.getPortfolio().reducePositions(ticker, quantity);
        validatePositive(quantity);
        user.increaseBalance(totalRevenue);
        return new Transaction(
                0L,
                user.getID(),
                ticker,
                TransactionType.SELL,
                quantity,
                pricePerShare,
                totalRevenue,
                LocalDateTime.now()
                );
    }

    private void validatePositive(BigDecimal value) {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Must be greater than zero");
        }
    }
}