package model;

import exception.InsufficientFundException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

public class User {
    public static final BigDecimal DEFAULT_INITIAL_BALANCE = new BigDecimal("10000.00");

    private final long id;
    private final String username;
    private final String passwordHash;
    private BigDecimal deposit;
    private BigDecimal balance;
    private final LocalDate dateCreated;
    private final Portfolio portfolio;

    public User(long id, String username, String passwordHash) {
        this(id, username, passwordHash, DEFAULT_INITIAL_BALANCE);
    }

    public User(long id, String username, String passwordHash, BigDecimal initialBalance) {
        this(id, username, passwordHash, initialBalance, initialBalance, LocalDate.now(), new Portfolio());
    }

    public User(
            long id,
            String username,
            String passwordHash,
            BigDecimal deposit,
            BigDecimal balance,
            LocalDate dateCreated,
            Portfolio portfolio
    ) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be blank");
        }
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("Password hash cannot be blank");
        }
        if (deposit == null || deposit.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Deposit cannot be negative");
        }
        if (balance == null || balance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Balance cannot be negative");
        }
        this.id = id;
        this.username = username.trim();
        this.passwordHash = passwordHash;
        this.deposit = deposit.setScale(2, RoundingMode.HALF_UP);
        this.balance = balance.setScale(2, RoundingMode.HALF_UP);
        this.dateCreated = Objects.requireNonNull(dateCreated, "Date created cannot be null");
        this.portfolio = Objects.requireNonNull(portfolio, "Portfolio cannot be null");
    }

    public BigDecimal reduceBalance(BigDecimal amount) {
        validatePositive(amount, "Amount");
        if (this.balance.compareTo(amount) < 0) {
            throw new InsufficientFundException("Not enough funds. Required: " + amount + ", available: " + this.balance);
        }
        this.balance = this.balance.subtract(amount).setScale(2, RoundingMode.HALF_UP);
        return this.balance;
    }

    public BigDecimal increaseBalance(BigDecimal amount) {
        validatePositive(amount, "Amount");
        this.balance = this.balance.add(amount).setScale(2, RoundingMode.HALF_UP);
        return this.balance;
    }

    public BigDecimal depositCash(BigDecimal cash) {
        validatePositive(cash, "Deposit");
        this.balance = this.balance.add(cash).setScale(2, RoundingMode.HALF_UP);
        this.deposit = this.deposit.add(cash).setScale(2, RoundingMode.HALF_UP);
        return this.balance;
    }

    public void resetAccount() {
        resetAccount(DEFAULT_INITIAL_BALANCE);
    }

    public void resetAccount(BigDecimal initialBalance) {
        validatePositive(initialBalance, "Initial balance");
        this.deposit = initialBalance.setScale(2, RoundingMode.HALF_UP);
        this.balance = initialBalance.setScale(2, RoundingMode.HALF_UP);
        this.portfolio.clear();
    }

    public long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public BigDecimal getDeposit() {
        return deposit;
    }

    public LocalDate getDateCreated() {
        return dateCreated;
    }

    public Portfolio getPortfolio() {
        return portfolio;
    }

    private static void validatePositive(BigDecimal value, String fieldName) {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(fieldName + " must be greater than zero");
        }
    }
}
