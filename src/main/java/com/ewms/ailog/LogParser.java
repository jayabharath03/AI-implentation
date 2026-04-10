package com.ewms.ailog;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LogParser {
    private static final Pattern REQUEST_PATTERN = Pattern.compile("requestId=([A-Za-z0-9-]+)");
    private static final Pattern ORDER_PATTERN = Pattern.compile("orderId=([A-Za-z0-9-]+)");
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public List<ParsedLogEvent> parseLines(List<String> lines) {
        List<ParsedLogEvent> events = new ArrayList<ParsedLogEvent>();
        for (String line : lines) {
            events.add(parseLine(line));
        }
        return events;
    }

    ParsedLogEvent parseLine(String line) {
        String[] parts = line.split("\\|", 4);
        LocalDateTime timestamp = parseDate(parts.length > 0 ? parts[0].trim() : null);
        String level = parts.length > 1 ? parts[1].trim() : "INFO";
        String service = parts.length > 2 ? parts[2].trim() : "EWMS";
        String message = parts.length > 3 ? parts[3].trim() : line;

        return new ParsedLogEvent(
                timestamp,
                level,
                service,
                extractValue(REQUEST_PATTERN, message),
                extractValue(ORDER_PATTERN, message),
                message
        );
    }

    private String extractValue(Pattern pattern, String input) {
        Matcher matcher = pattern.matcher(input == null ? "" : input);
        return matcher.find() ? matcher.group(1) : null;
    }

    private LocalDateTime parseDate(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            return LocalDateTime.parse(value, FORMATTER);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }
}
