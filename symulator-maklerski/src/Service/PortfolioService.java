package Service;

import model.Position;
import model.User;

import java.math.BigDecimal;

public class PortfolioService {

    public BigDecimal getUnrealizedProfitAndLoss(User user){
        return calculateTotalEquity(user).subtract(user.getDeposit());
    }

    public BigDecimal calculatePositionsValue(User user){
        BigDecimal value = BigDecimal.ZERO;
        for (Position position: user.getPortfolio().getPositions().values()){
            value.add(position.totalValueOfPosition());
        }
        return value;
    }

    public BigDecimal calculateTotalEquity(User user){
        return user.getBalance().add(calculatePositionsValue(user));
    }
}
