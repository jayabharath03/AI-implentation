package com.ewms.ailog;

import com.ewms.ailog.rules.ExternalTimeoutRule;
import com.ewms.ailog.rules.InventoryDepletedRule;
import com.ewms.ailog.rules.InventoryShortageRule;
import com.ewms.ailog.rules.OverPickedQuantityRule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class RootCauseEngine {
    private final List<RootCauseRule> rules;

    public RootCauseEngine(AnalyzerConfig config) {
        this.rules = new ArrayList<RootCauseRule>();
        this.rules.add(new OverPickedQuantityRule());
        this.rules.add(new InventoryDepletedRule(config.getInventoryDepletedMinHits()));
        this.rules.add(new InventoryShortageRule());
        this.rules.add(new ExternalTimeoutRule());
    }

    public RootCauseResult analyze(List<ParsedLogEvent> events) {
        List<RootCauseResult> matches = analyzeTopMatches(events, 1);
        if (matches.isEmpty()) {
            return unknownResult();
        }
        return matches.get(0);
    }

    public List<RootCauseResult> analyzeTopMatches(List<ParsedLogEvent> events, int maxResults) {
        List<RootCauseResult> matches = new ArrayList<RootCauseResult>();
        for (RootCauseRule rule : rules) {
            RootCauseResult result = rule.apply(events);
            if (result != null) {
                matches.add(result);
            }
        }

        Collections.sort(matches, new Comparator<RootCauseResult>() {
            @Override
            public int compare(RootCauseResult o1, RootCauseResult o2) {
                return Integer.compare(o2.getConfidence(), o1.getConfidence());
            }
        });

        if (matches.size() <= maxResults) {
            return matches;
        }
        return new ArrayList<RootCauseResult>(matches.subList(0, maxResults));
    }

    private RootCauseResult unknownResult() {
        return new RootCauseResult(
                RootCauseCategory.UNKNOWN,
                0,
                "No known pattern found in logs.",
                "Review full log window and add a new analyzer rule for this pattern.",
                Collections.<String>emptyList()
        );
    }
}
