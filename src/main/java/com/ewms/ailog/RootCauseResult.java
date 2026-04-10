package com.ewms.ailog;

import java.util.Collections;
import java.util.List;

public class RootCauseResult {
    private final RootCauseCategory category;
    private final int confidence;
    private final String summary;
    private final String recommendedAction;
    private final List<String> evidence;

    public RootCauseResult(RootCauseCategory category, int confidence, String summary, String recommendedAction, List<String> evidence) {
        this.category = category;
        this.confidence = confidence;
        this.summary = summary;
        this.recommendedAction = recommendedAction;
        this.evidence = evidence == null ? Collections.<String>emptyList() : evidence;
    }

    public RootCauseCategory getCategory() {
        return category;
    }

    public int getConfidence() {
        return confidence;
    }

    public String getSummary() {
        return summary;
    }

    public String getRecommendedAction() {
        return recommendedAction;
    }

    public List<String> getEvidence() {
        return evidence;
    }
}
