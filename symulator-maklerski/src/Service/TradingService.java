package Service;

import exception.InsufficientFundException;
import model.Transaction;
import model.TransactionType;
import model.User;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TradingService {

    public Transaction buyShares(User user, String ticker, BigDecimal quantity, BigDecimal pricePerShare){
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
}
