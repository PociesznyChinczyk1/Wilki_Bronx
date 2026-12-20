import Service.AuthService;
import Service.PortfolioService;
import Service.TradingService;
import api.MarketDataProvider;
import exception.InsufficientFundException;
import exception.InsufficientSharesException;
import model.Candle;
import model.PortfolioSummary;
import model.Transaction;
import model.TransactionType;
import model.User;
import repository.InMemoryTransactionRepository;
import repository.InMemoryUserRepository;
import repository.TransactionRepository;
import repository.UserRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        UserRepository userRepo = new InMemoryUserRepository();
        TransactionRepository txRepo = new InMemoryTransactionRepository();
        MarketDataProvider mockMarket = new MarketDataProvider() {
            private final Map<String, BigDecimal> prices = Map.of(
                    "AAPL", new BigDecimal("180.00"),
                    "NVDA", new BigDecimal("500.00"),
                    "MSFT", new BigDecimal("420.00")
            );

            @Override
            public BigDecimal getCurrentPrice(String ticker) {
                BigDecimal price = prices.get(ticker.toUpperCase());
                if (price == null) {
                    throw new IllegalArgumentException("Unknown ticker: " + ticker);
                }
                return price;
            }

            @Override
            public List<Candle> getHistoricalCandles(String ticker, String timeframe) {
                return List.of();
            }
        };

        AuthService authService = new AuthService(userRepo, txRepo);
        TradingService tradingService = new TradingService(mockMarket, userRepo, txRepo);
        PortfolioService portfolioService = new PortfolioService(mockMarket);

        User user = authService.register("piotr", "secret123");
        authService.login("piotr", "secret123");
        System.out.println("Zalogowano: " + user.getUsername() + ", saldo startowe: " + user.getBalance());

        Transaction t1 = tradingService.buyShares(user, "AAPL", new BigDecimal("2"), new BigDecimal("150.00"));
        System.out.println("Transakcja 1: " + t1);
        System.out.println("Saldo po zakupie 1: " + user.getBalance());

        Transaction t2 = tradingService.buyMarketOrder(user, "AAPL", new BigDecimal("1"));
        System.out.println("Transakcja 2: " + t2);

        PortfolioSummary summary = portfolioService.getPortfolioSummary(user);
        System.out.println("Podsumowanie portfela: equity=" + summary.totalEquity()
                + ", P&L=" + summary.totalUnrealizedPnL() + " (" + summary.totalUnrealizedPnLPercent() + "%)");

        try {
            tradingService.buyShares(user, "NVDA", new BigDecimal("100"), new BigDecimal("500.00"));
            System.out.println("BŁĄD: Powinien polecieć InsufficientFundException!");
        } catch (InsufficientFundException e) {
            System.out.println("SUKCES! Złapano oczekiwany wyjątek: " + e.getMessage());
        }

        try {
            tradingService.sellShares(user, "AAPL", new BigDecimal("99"), new BigDecimal("180.00"));
            System.out.println("BŁĄD: Powinien polecieć InsufficientSharesException!");
        } catch (InsufficientSharesException e) {
            System.out.println("SUKCES! Złapano oczekiwany wyjątek: " + e.getMessage());
        }

        System.out.println("Historia BUY dla AAPL: "
                + tradingService.getTransactionHistory(user, "AAPL", TransactionType.BUY).size() + " transakcje");
    }
}
