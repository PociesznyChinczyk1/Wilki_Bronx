import Service.TradingService;
import exception.InsufficientFundException;
import model.Transaction;
import model.User;

import java.math.BigDecimal;

public class Main {
    public static void main(String[] args){
            User user = new User(1, "piotr", "hash123");
            TradingService tradingService = new TradingService();

            Transaction t1 = tradingService.buyShares(user, "AAPL", new BigDecimal("2"), new BigDecimal("150.00"));
            System.out.println("Transakcja 1: " + t1);
            System.out.println("Saldo po zakupie 1: " + user.getBalance());


            try {
                tradingService.buyShares(user, "NVDA", new BigDecimal("10"), new BigDecimal("500.00"));
                System.out.println("BŁĄD: Powinien polecieć wyjątek!");
            } catch (InsufficientFundException e) {
                System.out.println("SUKCES! Złapano oczekiwany wyjątek: " + e.getMessage());
            }
        }

}