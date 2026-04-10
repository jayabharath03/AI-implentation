package com.ewms.ailog;

import java.util.List;

public interface RootCauseRule {
    RootCauseResult apply(List<ParsedLogEvent> events);
}
