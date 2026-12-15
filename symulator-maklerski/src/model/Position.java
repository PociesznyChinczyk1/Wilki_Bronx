package model;

import exception.InsufficientFundException;

import java.math.BigDecimal;

public class Position {
    private String ticker;
    // BigDecimal by nie było zaokrągleń
    private BigDecimal quantity;
    private BigDecimal average_price;

    public Position(String ticker, BigDecimal quantity, BigDecimal average_price) {
        this.ticker = ticker;
        this.quantity = quantity;
        this.average_price = average_price;
    }

    public void addShares(BigDecimal quantity, BigDecimal price){
        BigDecimal totalCost = this.average_price.multiply(this.quantity).add(price);
        this.quantity = this.quantity.add(quantity);
        this.average_price = totalCost.divide(this.quantity);
    }

    public void reduceShares(BigDecimal quantity){
        // compareTo 1 jak większa -1 jak mniejsza 0 równa
        if(quantity.compareTo(this.quantity) > 0){
            throw new InsufficientFundException("Not enough shares to sell");
        }
        this.quantity = this.quantity.subtract(quantity);
    }

    public BigDecimal totalValueOfPosition(){
        return this.quantity.multiply(this.average_price);
    }



    public String getTicker() {
        return ticker;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }
}
