package com.ewms.ailog.rules;

import com.ewms.ailog.ParsedLogEvent;
import com.ewms.ailog.RootCauseCategory;
import com.ewms.ailog.RootCauseResult;
import com.ewms.ailog.RootCauseRule;

import java.util.ArrayList;
import java.util.List;

public class InventoryDepletedRule implements RootCauseRule {
    private final int minHits;

    public InventoryDepletedRule(int minHits) {
        this.minHits = minHits;
    }

    @Override
    public RootCauseResult apply(List<ParsedLogEvent> events) {
        List<String> evidence = new ArrayList<String>();

        for (ParsedLogEvent event : events) {
            String message = event.getMessage();
            if (message != null && message.contains("goodsAvailQty: 0.0")) {
                evidence.add(message);
            }
        }

        if (evidence.size() >= minHits) {
            return new RootCauseResult(
                    RootCauseCategory.INVENTORY_DEPLETED,
                    85,
                    "Multiple goods entries show zero available quantity during auto-pick.",
                    "Recheck replenishment and reserved stock by goodsId before re-running auto-pick.",
                    evidence
            );
        }

        return null;
    }
}
