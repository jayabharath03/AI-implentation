package com.ewms.ailog;

import java.time.LocalDateTime;

public class ParsedLogEvent {
    private final LocalDateTime timestamp;
    private final String level;
    private final String service;
    private final String requestId;
    private final String orderId;
    private final String message;

    public ParsedLogEvent(LocalDateTime timestamp, String level, String service, String requestId, String orderId, String message) {
        this.timestamp = timestamp;
        this.level = level;
        this.service = service;
        this.requestId = requestId;
        this.orderId = orderId;
        this.message = message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getLevel() {
        return level;
    }

    public String getService() {
        return service;
    }

    public String getRequestId() {
        return requestId;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getMessage() {
        return message;
    }
}
