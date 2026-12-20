package model;

import exception.InsufficientSharesException;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class Portfolio {
    private final Map<String, Position> positions;

    public Portfolio() {
        this.positions = new LinkedHashMap<>();
    }

    public Portfolio(Map<String, Position> initialPositions) {
        this.positions = new LinkedHashMap<>();
        if (initialPositions != null) {
            for (Position position : initialPositions.values()) {
                this.positions.put(position.getTicker(), position);
            }
        }
    }

    public void addPosition(String ticker, BigDecimal quantity, BigDecimal price) {
        String normalized = normalizeTicker(ticker);
        Position existing = positions.get(normalized);
        if (existing == null) {
            positions.put(normalized, new Position(normalized, quantity, price));
        } else {
            existing.addShares(quantity, price);
        }
    }

    public void reducePosition(String ticker, BigDecimal quantity) {
        String normalized = normalizeTicker(ticker);
        Position existing = positions.get(normalized);
        if (existing == null) {
            throw new InsufficientSharesException("No shares of " + normalized + " to sell");
        }

        existing.reduceShares(quantity);

        if (existing.getQuantity().compareTo(BigDecimal.ZERO) == 0) {
            positions.remove(normalized);
        }
    }

    public Optional<Position> getPosition(String ticker) {
        if (ticker == null || ticker.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(positions.get(normalizeTicker(ticker)));
    }

    public Map<String, Position> getPositions() {
        return Collections.unmodifiableMap(positions);
    }

    public boolean isEmpty() {
        return positions.isEmpty();
    }

    public void clear() {
        positions.clear();
    }

    private static String normalizeTicker(String ticker) {
        if (ticker == null || ticker.isBlank()) {
            throw new IllegalArgumentException("Ticker cannot be blank");
        }
        return ticker.trim().toUpperCase();
    }
}
