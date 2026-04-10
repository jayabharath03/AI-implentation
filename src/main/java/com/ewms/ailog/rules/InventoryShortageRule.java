package com.ewms.ailog.rules;

import com.ewms.ailog.ParsedLogEvent;
import com.ewms.ailog.RootCauseCategory;
import com.ewms.ailog.RootCauseResult;
import com.ewms.ailog.RootCauseRule;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class InventoryShortageRule implements RootCauseRule {
    @Override
    public RootCauseResult apply(List<ParsedLogEvent> events) {
        List<String> evidence = new ArrayList<String>();
        for (ParsedLogEvent event : events) {
            String msg = event.getMessage() == null ? "" : event.getMessage().toLowerCase(Locale.ENGLISH);
            if (msg.contains("insufficient inventory") || msg.contains("stock not available")) {
                evidence.add(event.getMessage());
            }
        }

        if (!evidence.isEmpty()) {
            return new RootCauseResult(
                    RootCauseCategory.INVENTORY_SHORTAGE,
                    90,
                    "Allocation failed due to insufficient inventory.",
                    "Check available stock, reservations, and allocation rule priority for impacted SKU/location.",
                    evidence
            );
        }
        return null;
    }
}
