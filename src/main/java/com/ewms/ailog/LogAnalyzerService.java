package com.ewms.ailog;

import java.util.List;

public class LogAnalyzerService {
    private final LogParser parser;
    private final RootCauseEngine engine;
    private final NoiseFilter noiseFilter;

    public LogAnalyzerService() {
        this(AnalyzerConfig.fromSystemProperties());
    }

    public LogAnalyzerService(AnalyzerConfig config) {
        this.parser = new LogParser();
        this.engine = new RootCauseEngine(config);
        this.noiseFilter = new NoiseFilter(config);
    }

    public RootCauseResult analyzeRawLines(List<String> rawLines) {
        List<String> cleanedLines = noiseFilter.filter(rawLines);
        List<ParsedLogEvent> events = parser.parseLines(cleanedLines);
        return engine.analyze(events);
    }

    public LogAnalysisReport analyzeWithTopCauses(List<String> rawLines, int topN) {
        List<String> cleanedLines = noiseFilter.filter(rawLines);
        List<ParsedLogEvent> events = parser.parseLines(cleanedLines);
        String requestId = firstNonNullRequestId(events);
        String orderId = firstNonNullOrderId(events);
        return new LogAnalysisReport(
                requestId,
                orderId,
                rawLines == null ? 0 : rawLines.size(),
                cleanedLines.size(),
                engine.analyzeTopMatches(events, Math.max(topN, 1))
        );
    }

    private String firstNonNullRequestId(List<ParsedLogEvent> events) {
        for (ParsedLogEvent event : events) {
            if (event.getRequestId() != null) {
                return event.getRequestId();
            }
        }
        return null;
    }

    private String firstNonNullOrderId(List<ParsedLogEvent> events) {
        for (ParsedLogEvent event : events) {
            if (event.getOrderId() != null) {
                return event.getOrderId();
            }
        }
        return null;
    }
}
