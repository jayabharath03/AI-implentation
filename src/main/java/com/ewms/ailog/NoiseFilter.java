package com.ewms.ailog;

import java.util.ArrayList;
import java.util.List;

public class NoiseFilter {
    private final List<String> noiseKeywords;

    public NoiseFilter(AnalyzerConfig config) {
        this.noiseKeywords = config.getNoiseKeywords();
    }

    public List<String> filter(List<String> rawLines) {
        List<String> result = new ArrayList<String>();
        if (rawLines == null) {
            return result;
        }

        for (String line : rawLines) {
            if (!isNoise(line)) {
                result.add(line);
            }
        }
        return result;
    }

    boolean isNoise(String line) {
        if (line == null || line.trim().isEmpty()) {
            return true;
        }

        String message = line.toLowerCase();
        for (String keyword : noiseKeywords) {
            if (message.contains(keyword)) {
                return true;
            }
        }
        return false;
    }
}
