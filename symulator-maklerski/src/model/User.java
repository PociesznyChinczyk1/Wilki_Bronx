package model;

import exception.InsufficientFundException;

import java.math.BigDecimal;
import java.time.LocalDate;

public class User {
    private int ID;
    private String Username;
    private String  Password;
    private BigDecimal balance;
    private LocalDate DateCreated;
    private Portfolio portfolio;

    public User(int ID, String username, String password) {
        this.ID = ID;
        Username = username;
        Password = password;
        this.balance = new BigDecimal(100);
        this.portfolio = new Portfolio();
    }

    public BigDecimal reduceBalance(BigDecimal amount){
        if(this.balance.compareTo(amount) < 0){
            throw new InsufficientFundException("Not enough funds");
        }
        this.balance = this.balance.subtract(amount);
        return this.balance;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public Portfolio getPortfolio() {
        return portfolio;
    }

    public int getID() {
        return ID;
    }
}
