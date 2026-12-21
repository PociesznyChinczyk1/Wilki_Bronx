package repository;

import model.Transaction;
import model.TransactionType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryTransactionRepository implements TransactionRepository {
    private final List<Transaction> transactions = new CopyOnWriteArrayList<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    @Override
    public Transaction save(Transaction transaction) {
        transactions.add(transaction);
        return transaction;
    }

    @Override
    public List<Transaction> findByUserId(long userId) {
        return findByUserIdFiltered(userId, null, null);
    }

    @Override
    public List<Transaction> findByUserIdFiltered(long userId, String ticker, TransactionType type) {
        String normalizedTicker = (ticker == null || ticker.isBlank()) ? null : ticker.trim().toUpperCase();
        List<Transaction> result = new ArrayList<>();
        for (Transaction tx : transactions) {
            if (tx.userId() != userId) {
                continue;
            }
            if (normalizedTicker != null && !tx.ticker().equalsIgnoreCase(normalizedTicker)) {
                continue;
            }
            if (type != null && tx.type() != type) {
                continue;
            }
            result.add(tx);
        }
        result.sort(Comparator.comparing(Transaction::timestamp).thenComparingLong(Transaction::id));
        return result;
    }

    @Override
    public void deleteByUserId(long userId) {
        transactions.removeIf(tx -> tx.userId() == userId);
    }

    @Override
    public long nextId() {
        return idSequence.getAndIncrement();
    }
}
