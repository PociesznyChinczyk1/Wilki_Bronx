package model;

import exception.InsufficientFundException;

import java.math.BigDecimal;
import java.util.HashMap;

public class Portfolio {
    private HashMap<String, Position> positions;
    public Portfolio(){
        this.positions = new HashMap<>();
    }

    public void addPosition(String ticker, BigDecimal quantity, BigDecimal price){
        Position exsisting = positions.get(ticker);
        if(exsisting == null){
            positions.put(ticker, new Position(ticker, quantity, price));
        } else {
            exsisting.addShares(quantity, price);
        }
    }

    public void reducePositions(String ticker, BigDecimal quantity){
        Position exsisting = positions.get(ticker);
        if(exsisting == null){
            throw new InsufficientFundException("No shares to sell");
        }

        exsisting.reduceShares(quantity);

        if(exsisting.getQuantity().compareTo(BigDecimal.ZERO) == 0){
            positions.remove(ticker);
        }
    }

    public HashMap<String, Position> getPositions() {
        return positions;
    }
}