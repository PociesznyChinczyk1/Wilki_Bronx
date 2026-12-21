package api;

import model.Candle;

import java.math.BigDecimal;
import java.util.List;

public interface MarketDataProvider {
    BigDecimal getCurrentPrice(String ticker);

    List<Candle> getHistoricalCandles(String ticker, String timeframe);
}
