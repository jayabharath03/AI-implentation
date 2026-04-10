package com.ewms.ailog.rules;

import com.ewms.ailog.ParsedLogEvent;
import com.ewms.ailog.RootCauseCategory;
import com.ewms.ailog.RootCauseResult;
import com.ewms.ailog.RootCauseRule;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ExternalTimeoutRule implements RootCauseRule {
    @Override
    public RootCauseResult apply(List<ParsedLogEvent> events) {
        List<String> evidence = new ArrayList<String>();
        for (ParsedLogEvent event : events) {
            String msg = event.getMessage() == null ? "" : event.getMessage().toLowerCase(Locale.ENGLISH);
            if (msg.contains("timeout") || msg.contains("read timed out") || msg.contains("socket timeout")) {
                evidence.add(event.getMessage());
            }
        }

        if (!evidence.isEmpty()) {
            return new RootCauseResult(
                    RootCauseCategory.EXTERNAL_SYSTEM_TIMEOUT,
                    80,
                    "Picking/allocation flow failed due to external system timeout.",
                    "Check downstream API health, retry policy, and connection pool saturation.",
                    evidence
            );
        }
        return null;
    }
}
