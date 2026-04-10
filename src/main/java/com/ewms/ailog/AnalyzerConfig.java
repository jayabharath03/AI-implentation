package com.ewms.ailog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AnalyzerConfig {
    private final int inventoryDepletedMinHits;
    private final List<String> noiseKeywords;

    public AnalyzerConfig(int inventoryDepletedMinHits, List<String> noiseKeywords) {
        this.inventoryDepletedMinHits = inventoryDepletedMinHits;
        this.noiseKeywords = noiseKeywords == null ? Collections.<String>emptyList() : new ArrayList<String>(noiseKeywords);
    }

    public int getInventoryDepletedMinHits() {
        return inventoryDepletedMinHits;
    }

    public List<String> getNoiseKeywords() {
        return Collections.unmodifiableList(noiseKeywords);
    }

    public static AnalyzerConfig defaults() {
        List<String> patterns = new ArrayList<String>();
        patterns.add("mapping path: /ewms/mastersearch/searchhubshortname");
        patterns.add("y3 base search says event is");
        patterns.add("dispatch method: searchhubshortname");
        patterns.add("dispatch method: searchmovdoctypeshortname");
        patterns.add("new function:");
        patterns.add("forward path : /ewms/whsetransaction/toinitscr.do?");
        return new AnalyzerConfig(3, patterns);
    }

    public static AnalyzerConfig fromSystemProperties() {
        AnalyzerConfig defaults = defaults();
        int minHits = readInt("ailog.inventory.depleted.min.hits", defaults.getInventoryDepletedMinHits());
        return new AnalyzerConfig(minHits, defaults.getNoiseKeywords());
    }

    private static int readInt(String key, int fallback) {
        try {
            String value = System.getProperty(key);
            if (value == null || value.trim().isEmpty()) {
                return fallback;
            }
            return Integer.parseInt(value.trim());
        } catch (Exception ex) {
            return fallback;
        }
    }
}
