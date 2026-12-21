package repository;

import model.Transaction;
import model.TransactionType;

import java.util.List;

public interface TransactionRepository {
    Transaction save(Transaction transaction);

    List<Transaction> findByUserId(long userId);

    List<Transaction> findByUserIdFiltered(long userId, String ticker, TransactionType type);

    void deleteByUserId(long userId);

    long nextId();
}
