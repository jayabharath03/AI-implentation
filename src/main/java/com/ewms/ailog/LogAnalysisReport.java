package com.ewms.ailog;

import java.util.Collections;
import java.util.List;

public class LogAnalysisReport {
    private final String requestId;
    private final String orderId;
    private final int totalLines;
    private final int analyzedLines;
    private final List<RootCauseResult> topCauses;

    public LogAnalysisReport(String requestId, String orderId, int totalLines, int analyzedLines, List<RootCauseResult> topCauses) {
        this.requestId = requestId;
        this.orderId = orderId;
        this.totalLines = totalLines;
        this.analyzedLines = analyzedLines;
        this.topCauses = topCauses == null ? Collections.<RootCauseResult>emptyList() : topCauses;
    }

    public String getRequestId() {
        return requestId;
    }

    public String getOrderId() {
        return orderId;
    }

    public int getTotalLines() {
        return totalLines;
    }

    public int getAnalyzedLines() {
        return analyzedLines;
    }

    public List<RootCauseResult> getTopCauses() {
        return topCauses;
    }
}
