package com.ewms.ailog.rules;

import com.ewms.ailog.ParsedLogEvent;
import com.ewms.ailog.RootCauseCategory;
import com.ewms.ailog.RootCauseResult;
import com.ewms.ailog.RootCauseRule;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class OverPickedQuantityRule implements RootCauseRule {
    private static final Pattern NEGATIVE_BALANCE = Pattern.compile("balance to be picked:\\s*(-\\d+(?:\\.\\d+)?)");

    @Override
    public RootCauseResult apply(List<ParsedLogEvent> events) {
        List<String> evidence = new ArrayList<String>();
        for (ParsedLogEvent event : events) {
            String message = event.getMessage() == null ? "" : event.getMessage();
            Matcher matcher = NEGATIVE_BALANCE.matcher(message);
            if (matcher.find()) {
                evidence.add(message);
            }
        }

        if (!evidence.isEmpty()) {
            return new RootCauseResult(
                    RootCauseCategory.OVER_PICKED_QUANTITY,
                    95,
                    "Auto-pick flow over-picked inventory (negative remaining balance detected).",
                    "Validate pick rounding/UOM conversion and reverse excess picked quantity before retry.",
                    evidence
            );
        }

        return null;
    }
}
