package com.trading.ws.quote;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 【職責】模擬行情：維護最新價、產生下一筆 tick；供 REST／STOMP／gRPC 共用。
 * <p>【技巧】以 {@link ConcurrentHashMap} 存最新價；隨機微幅波動，教學用不必接真實交易所。
 * <p>【概念】單一 Service 多協定出口，避免 REST 與 gRPC 各寫一套定價邏輯。
 * <p>【邊界】不負責推播通道（見 {@code push.QuotePushService}）與 protobuf 組裝。
 */
@Service
public class QuoteService {

    private final Map<String, BigDecimal> lastPrices = new ConcurrentHashMap<>();
    private final List<String> symbols;

    /**
     * @param symbolsCsv 設定 {@code trading.market.symbols}（逗號分隔）
     */
    public QuoteService(@Value("${trading.market.symbols:AAPL,TSLA,2330}") String symbolsCsv) {
        this.symbols = Arrays.stream(symbolsCsv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(s -> s.toUpperCase(Locale.ROOT))
                .toList();
        for (String symbol : symbols) {
            lastPrices.put(symbol, seedPrice(symbol));
        }
    }

    /**
     * 回傳可交易代號清單（大寫）。
     */
    public List<String> listSymbols() {
        return List.copyOf(symbols);
    }

    /**
     * 是否為已知代號。
     */
    public boolean isKnownSymbol(String symbol) {
        return symbol != null && lastPrices.containsKey(normalize(symbol));
    }

    /**
     * 讀取目前最新價對應的一筆 tick（不推進模擬）。
     *
     * @throws IllegalArgumentException 未知代號
     */
    public QuoteTick getLatest(String symbol) {
        String key = requireKnown(symbol);
        BigDecimal last = lastPrices.get(key);
        return toTick(key, last);
    }

    /**
     * 推進一筆模擬波動並回傳新 tick。
     *
     * @throws IllegalArgumentException 未知代號
     */
    public QuoteTick nextTick(String symbol) {
        String key = requireKnown(symbol);
        BigDecimal prev = lastPrices.get(key);
        double factor = 1.0 + (ThreadLocalRandom.current().nextDouble() - 0.5) * 0.004;
        BigDecimal next = prev.multiply(BigDecimal.valueOf(factor)).setScale(2, RoundingMode.HALF_UP);
        if (next.compareTo(BigDecimal.valueOf(0.01)) < 0) {
            next = BigDecimal.valueOf(0.01);
        }
        lastPrices.put(key, next);
        return toTick(key, next);
    }

    private QuoteTick toTick(String symbol, BigDecimal last) {
        BigDecimal spread = last.multiply(BigDecimal.valueOf(0.0005)).setScale(2, RoundingMode.HALF_UP);
        if (spread.compareTo(BigDecimal.valueOf(0.01)) < 0) {
            spread = BigDecimal.valueOf(0.01);
        }
        return new QuoteTick(
                symbol,
                last.subtract(spread),
                last.add(spread),
                last,
                System.currentTimeMillis());
    }

    private String requireKnown(String symbol) {
        String key = normalize(symbol);
        if (!lastPrices.containsKey(key)) {
            throw new IllegalArgumentException("未知代號: " + symbol);
        }
        return key;
    }

    private static String normalize(String symbol) {
        return symbol.trim().toUpperCase(Locale.ROOT);
    }

    private static BigDecimal seedPrice(String symbol) {
        return switch (symbol) {
            case "AAPL" -> BigDecimal.valueOf(190.00);
            case "TSLA" -> BigDecimal.valueOf(250.00);
            case "2330" -> BigDecimal.valueOf(900.00);
            default -> BigDecimal.valueOf(100.00);
        };
    }
}
