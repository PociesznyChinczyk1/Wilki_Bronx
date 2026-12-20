package Service;

import api.MarketDataProvider;
import model.Transaction;
import model.TransactionType;
import model.User;
import repository.TransactionRepository;
import repository.UserRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class TradingService {
    public static final BigDecimal DEFAULT_COMMISSION_RATE = new BigDecimal("0.001"); // 0.1%

    private final MarketDataProvider marketDataProvider;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final BigDecimal commissionRate;

    public TradingService(
            MarketDataProvider marketDataProvider,
            UserRepository userRepository,
            TransactionRepository transactionRepository
    ) {
        this(marketDataProvider, userRepository, transactionRepository, DEFAULT_COMMISSION_RATE);
    }

    public TradingService(
            MarketDataProvider marketDataProvider,
            UserRepository userRepository,
            TransactionRepository transactionRepository,
            BigDecimal commissionRate
    ) {
        this.marketDataProvider = marketDataProvider;
        this.userRepository = Objects.requireNonNull(userRepository, "UserRepository cannot be null");
        this.transactionRepository = Objects.requireNonNull(transactionRepository, "TransactionRepository cannot be null");
        if (commissionRate == null || commissionRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Commission rate cannot be negative");
        }
        this.commissionRate = commissionRate;
    }

    public Transaction buyMarketOrder(User user, String ticker, BigDecimal quantity) {
        String normalized = normalizeTicker(ticker);
        BigDecimal currentPrice = requireMarketPrice(normalized);
        return buyShares(user, normalized, quantity, currentPrice);
    }

    public Transaction buyByAmount(User user, String ticker, BigDecimal dollarAmount) {
        Objects.requireNonNull(user, "User cannot be null");
        String normalized = normalizeTicker(ticker);
        validatePositive(dollarAmount, "Amount");

        BigDecimal currentPrice = requireMarketPrice(normalized);
        BigDecimal netForShares = dollarAmount.divide(BigDecimal.ONE.add(commissionRate), 8, RoundingMode.DOWN);
        BigDecimal quantity = netForShares.divide(currentPrice, 6, RoundingMode.DOWN);
        if (quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount is too small to buy any shares of " + normalized);
        }

        return buyShares(user, normalized, quantity, currentPrice);
    }

    public Transaction buyShares(User user, String ticker, BigDecimal quantity, BigDecimal pricePerShare) {
        Objects.requireNonNull(user, "User cannot be null");
        String normalized = normalizeTicker(ticker);
        validatePositive(quantity, "Quantity");
        validatePositive(pricePerShare, "Price per share");

        BigDecimal grossAmount = quantity.multiply(pricePerShare).setScale(2, RoundingMode.HALF_UP);
        BigDecimal commission = calculateCommission(grossAmount);
        BigDecimal totalCost = grossAmount.add(commission);

        user.reduceBalance(totalCost);
        user.getPortfolio().addPosition(normalized, quantity, pricePerShare);

        Transaction transaction = new Transaction(
                transactionRepository.nextId(),
                user.getId(),
                normalized,
                TransactionType.BUY,
                quantity,
                pricePerShare,
                commission,
                totalCost,
                LocalDateTime.now()
        );

        userRepository.save(user);
        return transactionRepository.save(transaction);
    }

    public Transaction sellMarketOrder(User user, String ticker, BigDecimal quantity) {
        String normalized = normalizeTicker(ticker);
        BigDecimal currentPrice = requireMarketPrice(normalized);
        return sellShares(user, normalized, quantity, currentPrice);
    }

    public Transaction sellShares(User user, String ticker, BigDecimal quantity, BigDecimal pricePerShare) {
        Objects.requireNonNull(user, "User cannot be null");
        String normalized = normalizeTicker(ticker);
        validatePositive(quantity, "Quantity");
        validatePositive(pricePerShare, "Price per share");

        BigDecimal grossRevenue = quantity.multiply(pricePerShare).setScale(2, RoundingMode.HALF_UP);
        BigDecimal commission = calculateCommission(grossRevenue);
        BigDecimal netRevenue = grossRevenue.subtract(commission);

        user.getPortfolio().reducePosition(normalized, quantity);
        if (netRevenue.compareTo(BigDecimal.ZERO) > 0) {
            user.increaseBalance(netRevenue);
        }

        Transaction transaction = new Transaction(
                transactionRepository.nextId(),
                user.getId(),
                normalized,
                TransactionType.SELL,
                quantity,
                pricePerShare,
                commission,
                netRevenue,
                LocalDateTime.now()
        );

        userRepository.save(user);
        return transactionRepository.save(transaction);
    }

    public List<Transaction> getTransactionHistory(User user) {
        Objects.requireNonNull(user, "User cannot be null");
        return transactionRepository.findByUserId(user.getId());
    }

    public List<Transaction> getTransactionHistory(User user, String tickerFilter, TransactionType typeFilter) {
        Objects.requireNonNull(user, "User cannot be null");
        return transactionRepository.findByUserIdFiltered(user.getId(), tickerFilter, typeFilter);
    }

    public String exportTransactionsToCsv(User user) {
        List<Transaction> history = getTransactionHistory(user);
        StringBuilder sb = new StringBuilder();
        sb.append("id,userId,ticker,type,quantity,pricePerShare,commission,totalAmount,timestamp\n");
        for (Transaction tx : history) {
            sb.append(tx.id()).append(',')
                    .append(tx.userId()).append(',')
                    .append(tx.ticker()).append(',')
                    .append(tx.type()).append(',')
                    .append(tx.quantity().toPlainString()).append(',')
                    .append(tx.pricePerShare().toPlainString()).append(',')
                    .append(tx.commission().toPlainString()).append(',')
                    .append(tx.totalAmount().toPlainString()).append(',')
                    .append(tx.timestamp()).append('\n');
        }
        return sb.toString();
    }

    public BigDecimal getCommissionRate() {
        return commissionRate;
    }

    private BigDecimal calculateCommission(BigDecimal grossAmount) {
        return grossAmount.multiply(commissionRate).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal requireMarketPrice(String normalizedTicker) {
        if (marketDataProvider == null) {
            throw new IllegalStateException("MarketDataProvider is not configured");
        }
        BigDecimal price = marketDataProvider.getCurrentPrice(normalizedTicker);
        validatePositive(price, "Market price for " + normalizedTicker);
        return price;
    }

    private static String normalizeTicker(String ticker) {
        if (ticker == null || ticker.isBlank()) {
            throw new IllegalArgumentException("Ticker cannot be blank");
        }
        return ticker.trim().toUpperCase();
    }

    private static void validatePositive(BigDecimal value, String fieldName) {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(fieldName + " must be greater than zero");
        }
    }
}
