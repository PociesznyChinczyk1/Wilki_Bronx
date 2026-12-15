package model;

import exception.InsufficientFundException;

import java.math.BigDecimal;
import java.time.LocalDate;

public class User {
    private int ID;
    private String Username;
    private String  Password;
    private BigDecimal Deposit = BigDecimal.valueOf(100);
    private BigDecimal balance;
    private LocalDate DateCreated;
    private Portfolio portfolio;

    public User(int ID, String username, String password) {
        this.ID = ID;
        Username = username;
        Password = password;
        this.balance = Deposit;
        this.portfolio = new Portfolio();
    }

    public BigDecimal reduceBalance(BigDecimal amount){
        if(this.balance.compareTo(amount) < 0){
            throw new InsufficientFundException("Not enough funds");
        }
        this.balance = this.balance.subtract(amount);
        return this.balance;
    }

    public BigDecimal DepositCash(BigDecimal cash){
        if(cash.compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("Deposit must be greater than zero");
        }
        this.balance.add(cash);
        this.Deposit.add(cash);
        return this.Deposit;
    }

    public BigDecimal increaseBalance(BigDecimal amount){
        if(amount.compareTo(BigDecimal.ZERO) < 0){
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        this.balance = this.balance.add(amount);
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

    public BigDecimal getDeposit() {
        return Deposit;
    }
}
